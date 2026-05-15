package com.shakti.unnati.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(group: GroupEntity)
    @Update suspend fun update(group: GroupEntity)
    @Delete suspend fun delete(group: GroupEntity)
    @Query("SELECT * FROM groups ORDER BY createdAt DESC") fun getAllGroups(): Flow<List<GroupEntity>>
    @Query("SELECT * FROM groups WHERE groupId=:groupId LIMIT 1") fun getGroup(groupId: String): Flow<GroupEntity?>
}

@Dao
interface MemberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(member: MemberEntity)
    @Update suspend fun update(member: MemberEntity)
    @Delete suspend fun delete(member: MemberEntity)
    @Query("SELECT * FROM members WHERE groupId=:groupId ORDER BY fullName") fun getMembersByGroup(groupId: String): Flow<List<MemberEntity>>
    @Query("SELECT * FROM members WHERE memberId=:memberId LIMIT 1") suspend fun getMember(memberId: String): MemberEntity?
}

@Dao
interface SavingsDao {
    @Insert suspend fun insert(saving: SavingEntity)
    @Query("SELECT COUNT(*) FROM savings WHERE memberId=:memberId AND weekKey=:weekKey") suspend fun duplicateCount(memberId: String, weekKey: String): Int
    @Query("SELECT * FROM savings WHERE groupId=:groupId ORDER BY date DESC") fun getSavingsByGroup(groupId: String): Flow<List<SavingEntity>>
    @Query("SELECT IFNULL(SUM(amount),0) FROM savings WHERE groupId=:groupId AND status='PAID'") fun totalSavings(groupId: String): Flow<Double>
    @Query("SELECT COUNT(*) FROM savings WHERE groupId=:groupId AND weekKey=:weekKey AND status='PAID'") fun paidCount(groupId: String, weekKey: String): Flow<Int>
    @Query("SELECT COUNT(*) FROM savings WHERE groupId=:groupId AND weekKey=:weekKey AND status='PENDING'") fun pendingCount(groupId: String, weekKey: String): Flow<Int>
}

@Dao
interface LoanDao {
    @Insert suspend fun insert(loan: LoanEntity)
    @Update suspend fun update(loan: LoanEntity)
    @Query("SELECT * FROM loans WHERE groupId=:groupId ORDER BY createdAt DESC") fun getLoansByGroup(groupId: String): Flow<List<LoanEntity>>
    @Query("SELECT * FROM loans WHERE memberId=:memberId AND isPaid=0 LIMIT 1") suspend fun getActiveLoanByMember(memberId: String): LoanEntity?
    @Query("SELECT IFNULL(SUM(outstandingBalance),0) FROM loans WHERE groupId=:groupId AND isPaid=0") fun activeOutstanding(groupId: String): Flow<Double>
    @Query("SELECT IFNULL(SUM(totalRepayable - principalAmount),0) FROM loans WHERE groupId=:groupId") fun interestEarned(groupId: String): Flow<Double>
}

@Dao
interface RepaymentDao {
    @Insert suspend fun insert(repayment: RepaymentEntity)
    @Query("SELECT * FROM repayments WHERE loanId=:loanId ORDER BY date DESC") fun getRepaymentsByLoan(loanId: String): Flow<List<RepaymentEntity>>
    @Query("SELECT * FROM repayments WHERE groupId=:groupId ORDER BY date DESC") fun getRepaymentsByGroup(groupId: String): Flow<List<RepaymentEntity>>
}
