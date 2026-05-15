package com.shakti.unnati.data

import com.shakti.unnati.util.currentWeekKey
import com.shakti.unnati.util.formatDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class SHGRepository(private val db: AppDatabase) {
    fun groups(): Flow<List<GroupEntity>> = db.groupDao().getAllGroups()
    fun group(groupId: String): Flow<GroupEntity?> = db.groupDao().getGroup(groupId)
    suspend fun addGroup(name: String, day: String, capital: Double): String {
        val id = UUID.randomUUID().toString()
        db.groupDao().insert(GroupEntity(id, name.trim(), day.trim(), capital))
        return id
    }

    fun members(groupId: String): Flow<List<MemberEntity>> = db.memberDao().getMembersByGroup(groupId)
    suspend fun addMember(groupId: String, name: String, phone: String, address: String, weekly: Double, photo: String?) {
        db.memberDao().insert(MemberEntity(UUID.randomUUID().toString(), groupId, name.trim(), phone.trim(), address.trim(), weeklyContribution = weekly, photoUri = photo?.trim()))
    }
    suspend fun updateMember(member: MemberEntity) = db.memberDao().update(member)
    suspend fun deleteMember(member: MemberEntity) = db.memberDao().delete(member)

    fun savings(groupId: String): Flow<List<SavingEntity>> = db.savingsDao().getSavingsByGroup(groupId)
    fun totalSavings(groupId: String): Flow<Double> = db.savingsDao().totalSavings(groupId)
    fun paidCount(groupId: String): Flow<Int> = db.savingsDao().paidCount(groupId, currentWeekKey())
    fun pendingCount(groupId: String): Flow<Int> = db.savingsDao().pendingCount(groupId, currentWeekKey())

    suspend fun addSaving(groupId: String, member: MemberEntity, amount: Double, paid: Boolean): Result<Unit> = runCatching {
        val week = currentWeekKey()
        if (db.savingsDao().duplicateCount(member.memberId, week) > 0) error("Savings already marked for this week")
        db.savingsDao().insert(SavingEntity(UUID.randomUUID().toString(), groupId, member.memberId, if (paid) amount else 0.0, System.currentTimeMillis(), week, if (paid) "PAID" else "PENDING"))
    }

    fun loans(groupId: String): Flow<List<LoanEntity>> = db.loanDao().getLoansByGroup(groupId)
    fun activeOutstanding(groupId: String): Flow<Double> = db.loanDao().activeOutstanding(groupId)
    fun interestEarned(groupId: String): Flow<Double> = db.loanDao().interestEarned(groupId)

    suspend fun addLoan(groupId: String, memberId: String, principal: Double, rate: Double, months: Int): Result<Unit> = runCatching {
        if (db.loanDao().getActiveLoanByMember(memberId) != null) error("Member already has an active loan")
        val interest = (principal * rate * months) / 100.0
        val total = principal + interest
        db.loanDao().insert(LoanEntity(UUID.randomUUID().toString(), groupId, memberId, principal, rate, months, total, total))
    }

    fun repaymentsByLoan(loanId: String): Flow<List<RepaymentEntity>> = db.repaymentDao().getRepaymentsByLoan(loanId)
    suspend fun addRepayment(groupId: String, loan: LoanEntity, amount: Double): Result<Unit> = runCatching {
        if (amount <= 0) error("Enter valid repayment amount")
        db.repaymentDao().insert(RepaymentEntity(UUID.randomUUID().toString(), groupId, loan.loanId, amount))
        val newBalance = (loan.outstandingBalance - amount).coerceAtLeast(0.0)
        db.loanDao().update(loan.copy(outstandingBalance = newBalance, isPaid = newBalance <= 0.0))
    }

    fun groupCapital(groupId: String): Flow<Double> = combine(group(groupId), totalSavings(groupId), activeOutstanding(groupId), interestEarned(groupId)) { g, s, o, i ->
        (g?.initialCapital ?: 0.0) + s + i - o
    }

    fun transactions(groupId: String): Flow<List<TransactionItem>> = combine(
        members(groupId), db.savingsDao().getSavingsByGroup(groupId), loans(groupId), db.repaymentDao().getRepaymentsByGroup(groupId)
    ) { members, savings, loans, repayments ->
        val names = members.associate { it.memberId to it.fullName }
        val loanToMember = loans.associate { it.loanId to it.memberId }
        val s = savings.map { TransactionItem(if (it.status == "PAID") "Savings Paid" else "Savings Pending", names[it.memberId] ?: "Member", it.amount, it.date, true) }
        val l = loans.map { TransactionItem("Loan Disbursed", names[it.memberId] ?: "Member", it.principalAmount, it.createdAt, false) }
        val r = repayments.map { TransactionItem("Repayment", names[loanToMember[it.loanId]] ?: "Member", it.amount, it.date, true) }
        (s + l + r).sortedByDescending { it.date }
    }

    fun exportText(group: GroupEntity?, savings: Double, outstanding: Double, interest: Double, capital: Double, tx: List<TransactionItem>): String {
        val recent = tx.take(6).joinToString("\n") { "- ${it.title}: ${it.memberName}, ₹${"%,.0f".format(it.amount)} on ${formatDate(it.date)}" }
        return """
            Mahila-Shakti Unnati - SHG Report
            Group: ${group?.groupName ?: "Selected Group"}
            Date: ${formatDate(System.currentTimeMillis())}

            Total Savings: ₹${"%,.0f".format(savings)}
            Active Loans Outstanding: ₹${"%,.0f".format(outstanding)}
            Interest Earned: ₹${"%,.0f".format(interest)}
            Group Capital: ₹${"%,.0f".format(capital)}

            Recent Transactions:
            ${if (recent.isBlank()) "No transactions yet" else recent}
        """.trimIndent()
    }
}
