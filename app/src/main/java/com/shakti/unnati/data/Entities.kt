package com.shakti.unnati.data

import androidx.room.*

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val groupId: String,
    val groupName: String,
    val meetingDay: String,
    val initialCapital: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "members",
    foreignKeys = [ForeignKey(entity = GroupEntity::class, parentColumns = ["groupId"], childColumns = ["groupId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("groupId")]
)
data class MemberEntity(
    @PrimaryKey val memberId: String,
    val groupId: String,
    val fullName: String,
    val phone: String,
    val address: String,
    val joinedDate: Long = System.currentTimeMillis(),
    val weeklyContribution: Double,
    val photoUri: String? = null
)

@Entity(
    tableName = "savings",
    foreignKeys = [
        ForeignKey(entity = GroupEntity::class, parentColumns = ["groupId"], childColumns = ["groupId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MemberEntity::class, parentColumns = ["memberId"], childColumns = ["memberId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("groupId"), Index("memberId"), Index(value = ["memberId", "weekKey"], unique = true)]
)
data class SavingEntity(
    @PrimaryKey val savingId: String,
    val groupId: String,
    val memberId: String,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val weekKey: String,
    val status: String // PAID / PENDING
)

@Entity(
    tableName = "loans",
    foreignKeys = [
        ForeignKey(entity = GroupEntity::class, parentColumns = ["groupId"], childColumns = ["groupId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = MemberEntity::class, parentColumns = ["memberId"], childColumns = ["memberId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("groupId"), Index("memberId")]
)
data class LoanEntity(
    @PrimaryKey val loanId: String,
    val groupId: String,
    val memberId: String,
    val principalAmount: Double,
    val interestRate: Double,
    val durationMonths: Int,
    val totalRepayable: Double,
    val outstandingBalance: Double,
    val isPaid: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "repayments",
    foreignKeys = [
        ForeignKey(entity = GroupEntity::class, parentColumns = ["groupId"], childColumns = ["groupId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = LoanEntity::class, parentColumns = ["loanId"], childColumns = ["loanId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("groupId"), Index("loanId")]
)
data class RepaymentEntity(
    @PrimaryKey val repaymentId: String,
    val groupId: String,
    val loanId: String,
    val amount: Double,
    val date: Long = System.currentTimeMillis()
)

data class TransactionItem(
    val title: String,
    val memberName: String,
    val amount: Double,
    val date: Long,
    val isPositive: Boolean
)
