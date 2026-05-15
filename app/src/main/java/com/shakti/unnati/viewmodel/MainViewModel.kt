package com.shakti.unnati.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.shakti.unnati.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(private val repo: SHGRepository) : ViewModel() {
    fun groups() = repo.groups()
    fun group(groupId: String) = repo.group(groupId)
    fun members(groupId: String) = repo.members(groupId)
    fun savings(groupId: String) = repo.savings(groupId)
    fun loans(groupId: String) = repo.loans(groupId)
    fun repayments(loanId: String) = repo.repaymentsByLoan(loanId)
    fun totalSavings(groupId: String) = repo.totalSavings(groupId)
    fun activeOutstanding(groupId: String) = repo.activeOutstanding(groupId)
    fun interestEarned(groupId: String) = repo.interestEarned(groupId)
    fun groupCapital(groupId: String) = repo.groupCapital(groupId)
    fun transactions(groupId: String) = repo.transactions(groupId)
    fun paidCount(groupId: String) = repo.paidCount(groupId)
    fun pendingCount(groupId: String) = repo.pendingCount(groupId)

    fun addGroup(name: String, day: String, capital: Double, done: (String) -> Unit) = viewModelScope.launch { done(repo.addGroup(name, day, capital)) }
    fun addMember(groupId: String, name: String, phone: String, address: String, weekly: Double, photo: String?, done: () -> Unit) = viewModelScope.launch { repo.addMember(groupId, name, phone, address, weekly, photo); done() }
    fun updateMember(member: MemberEntity, done: () -> Unit) = viewModelScope.launch { repo.updateMember(member); done() }
    fun deleteMember(member: MemberEntity) = viewModelScope.launch { repo.deleteMember(member) }
    fun addSaving(groupId: String, member: MemberEntity, amount: Double, paid: Boolean, done: (String) -> Unit) = viewModelScope.launch { val r = repo.addSaving(groupId, member, amount, paid); done(r.exceptionOrNull()?.message ?: if (paid) "Savings collected" else "Marked pending") }
    fun addLoan(groupId: String, memberId: String, p: Double, r: Double, months: Int, done: (String, Boolean) -> Unit) = viewModelScope.launch { val res = repo.addLoan(groupId, memberId, p, r, months); done(res.exceptionOrNull()?.message ?: "Loan created successfully", res.isSuccess) }
    fun addRepayment(groupId: String, loan: LoanEntity, amount: Double, done: (String, Boolean) -> Unit) = viewModelScope.launch { val res = repo.addRepayment(groupId, loan, amount); done(res.exceptionOrNull()?.message ?: "Repayment saved", res.isSuccess) }
    fun exportText(group: GroupEntity?, savings: Double, outstanding: Double, interest: Double, capital: Double, tx: List<TransactionItem>) = repo.exportText(group, savings, outstanding, interest, capital, tx)
}

class MainViewModelFactory(private val repo: SHGRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(repo) as T
}
