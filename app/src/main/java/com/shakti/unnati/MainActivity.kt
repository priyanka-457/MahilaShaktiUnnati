package com.shakti.unnati

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import coil.compose.AsyncImage
import com.shakti.unnati.data.*
import com.shakti.unnati.ui.MahilaTheme
import com.shakti.unnati.ui.Pink
import com.shakti.unnati.ui.Purple
import com.shakti.unnati.ui.Success
import com.shakti.unnati.util.formatDate
import com.shakti.unnati.viewmodel.MainViewModel
import com.shakti.unnati.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {
    private val repo by lazy {
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "mahila_shakti_multi_group.db"
        )
            .addMigrations(MIGRATION_1_2)
            .build()

        SHGRepository(db)
    }

    private val vm by viewModels<MainViewModel> {
        MainViewModelFactory(repo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MahilaTheme {
                App(vm)
            }
        }
    }
}

sealed class Screen {
    object Splash : Screen()
    object Welcome : Screen()
    object Groups : Screen()
    object CreateGroup : Screen()
    object Dashboard : Screen()
    object Members : Screen()
    object AddMember : Screen()
    object EditMember : Screen()
    object Savings : Screen()
    object Loans : Screen()
    object AddLoan : Screen()
    object LoanDetails : Screen()
    object History : Screen()
    object Export : Screen()
}

@Composable
fun App(vm: MainViewModel) {
    var screen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var groupId by remember { mutableStateOf<String?>(null) }
    var selectedLoan by remember { mutableStateOf<LoanEntity?>(null) }
    var selectedMember by remember { mutableStateOf<MemberEntity?>(null) }
    val snackbar = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->

        Box(Modifier.padding(padding)) {
            when (screen) {
                Screen.Splash -> SplashScreen {
                    screen = Screen.Welcome
                }

                Screen.Welcome -> WelcomeScreen {
                    screen = Screen.Groups
                }

                Screen.Groups -> GroupListScreen(
                    vm = vm,
                    onCreate = { screen = Screen.CreateGroup },
                    onOpen = {
                        groupId = it
                        screen = Screen.Dashboard
                    }
                )

                Screen.CreateGroup -> CreateGroupScreen(
                    vm = vm,
                    onDone = {
                        groupId = it
                        screen = Screen.Dashboard
                    },
                    onBack = { screen = Screen.Groups }
                )

                Screen.Dashboard -> groupId?.let {
                    DashboardScreen(
                        vm = vm,
                        groupId = it,
                        onGroups = { screen = Screen.Groups },
                        onMembers = { screen = Screen.Members },
                        onSavings = { screen = Screen.Savings },
                        onLoans = { screen = Screen.Loans },
                        onHistory = { screen = Screen.History },
                        onExport = { screen = Screen.Export }
                    )
                }

                Screen.Members -> groupId?.let {
                    MembersScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Dashboard },
                        onAdd = { screen = Screen.AddMember },
                        onEdit = {
                            selectedMember = it
                            screen = Screen.EditMember
                        }
                    )
                }

                Screen.AddMember -> groupId?.let {
                    AddMemberScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Members },
                        show = { message -> snackbar.showSnackbar(message) }
                    )
                }

                Screen.EditMember -> selectedMember?.let {
                    EditMemberScreen(
                        vm = vm,
                        member = it,
                        onBack = { screen = Screen.Members }
                    )
                }

                Screen.Savings -> groupId?.let {
                    SavingsScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Dashboard },
                        show = { message -> snackbar.showSnackbar(message) }
                    )
                }

                Screen.Loans -> groupId?.let {
                    LoansScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Dashboard },
                        onAdd = { screen = Screen.AddLoan },
                        onOpen = { loan ->
                            selectedLoan = loan
                            screen = Screen.LoanDetails
                        }
                    )
                }

                Screen.AddLoan -> groupId?.let {
                    AddLoanScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Loans },
                        show = { message -> snackbar.showSnackbar(message) }
                    )
                }

                Screen.LoanDetails -> groupId?.let { gid ->
                    selectedLoan?.let { loan ->
                        LoanDetailsScreen(
                            vm = vm,
                            groupId = gid,
                            loan = loan,
                            onBack = { screen = Screen.Loans },
                            show = { message -> snackbar.showSnackbar(message) }
                        )
                    }
                }

                Screen.History -> groupId?.let {
                    HistoryScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Dashboard }
                    )
                }

                Screen.Export -> groupId?.let {
                    ExportScreen(
                        vm = vm,
                        groupId = it,
                        onBack = { screen = Screen.Dashboard }
                    )
                }
            }
        }
    }
}

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Purple, Pink))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            Text(
                "Mahila-Shakti\nUnnati",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 44.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Your SHG Digital Accountant",
                color = Color.White.copy(.9f),
                fontSize = 18.sp
            )

            Spacer(Modifier.height(36.dp))

            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    "Get Started",
                    color = Purple,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(onOpenGroups: () -> Unit) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(22.dp),
        verticalArrangement = Arrangement.Center
    ) {
        item {
            Text(
                "Build your SHG\nfinancial future",
                fontSize = 38.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Black,
                color = Purple
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "Create and manage multiple groups, members, savings, loans, repayments, and reports completely offline.",
                color = Color.Gray,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(30.dp))

            PrimaryButton("Open SHG Groups", onClick = onOpenGroups)
        }
    }
}

@Composable
fun AppTop(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                TextButton(onClick = onBack) {
                    Text("Back")
                }
            }

            Text(
                title,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = Purple,
                modifier = Modifier.weight(1f)
            )
        }

        if (subtitle != null) {
            Text(
                subtitle,
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) = Button(
    onClick = onClick,
    enabled = enabled,
    modifier = Modifier
        .fillMaxWidth()
        .height(56.dp),
    shape = RoundedCornerShape(18.dp),
    colors = ButtonDefaults.buttonColors(containerColor = Purple)
) {
    Text(
        text,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )
}

@Composable
fun Field(
    value: String,
    label: String,
    keyboard: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) = OutlinedTextField(
    value = value,
    onValueChange = onChange,
    label = { Text(label) },
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = keyboard),
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp)
)

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String = "",
    accent: Color = Purple,
    modifier: Modifier = Modifier
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                title,
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                value,
                color = accent,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun StatusChip(text: String, success: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (success) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    ) {
        Text(
            text,
            color = if (success) Success else Color(0xFFC62828),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun GroupListScreen(
    vm: MainViewModel,
    onCreate: () -> Unit,
    onOpen: (String) -> Unit
) {
    val groups by vm.groups().collectAsState(initial = emptyList())

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AppTop(
                "SHG Groups",
                subtitle = "Create, select, and manage each group separately"
            )
        }

        item {
            PrimaryButton("Create New Group", onClick = onCreate)
        }

        if (groups.isEmpty()) {
            item {
                EmptyState("No groups yet. Create your first SHG group.")
            }
        }

        items(groups) { group ->
            Card(
                onClick = { onOpen(group.groupId) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color.White)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text(
                        group.groupName,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = Purple
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Meeting: ${group.meetingDay}",
                        color = Color.Gray
                    )

                    Text(
                        "Initial Capital: ₹${"%,.0f".format(group.initialCapital)}",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun CreateGroupScreen(
    vm: MainViewModel,
    onDone: (String) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("Monday") }
    var capital by remember { mutableStateOf("") }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop(
                "Create SHG Group",
                onBack,
                "Every group will have separate members, loans, savings, and reports"
            )
        }

        item {
            Field(name, "Group Name", onChange = { name = it })
        }

        item {
            Field(day, "Meeting Day", onChange = { day = it })
        }

        item {
            Field(
                capital,
                "Initial Capital",
                KeyboardType.Number,
                onChange = { capital = it }
            )
        }

        item {
            PrimaryButton(
                "Save Group",
                enabled = name.isNotBlank()
            ) {
                vm.addGroup(
                    name,
                    day,
                    capital.toDoubleOrNull() ?: 0.0,
                    onDone
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    vm: MainViewModel,
    groupId: String,
    onGroups: () -> Unit,
    onMembers: () -> Unit,
    onSavings: () -> Unit,
    onLoans: () -> Unit,
    onHistory: () -> Unit,
    onExport: () -> Unit
) {
    val group by vm.group(groupId).collectAsState(initial = null)
    val savings by vm.totalSavings(groupId).collectAsState(initial = 0.0)
    val outstanding by vm.activeOutstanding(groupId).collectAsState(initial = 0.0)
    val interest by vm.interestEarned(groupId).collectAsState(initial = 0.0)
    val capital by vm.groupCapital(groupId).collectAsState(initial = 0.0)
    val tx by vm.transactions(groupId).collectAsState(initial = emptyList())
    val paid by vm.paidCount(groupId).collectAsState(initial = 0)
    val pending by vm.pendingCount(groupId).collectAsState(initial = 0)

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    group?.groupName ?: "Dashboard",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = Purple,
                    modifier = Modifier.weight(1f)
                )

                TextButton(onClick = onGroups) {
                    Text("Groups")
                }
            }
        }

        item {
            MetricCard(
                "GROUP CAPITAL",
                "₹${"%,.0f".format(capital)}",
                "Savings + interest - active loans"
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricCard(
                    "TOTAL SAVINGS",
                    "₹${"%,.0f".format(savings)}",
                    modifier = Modifier.weight(1f)
                )

                MetricCard(
                    "ACTIVE LOANS",
                    "₹${"%,.0f".format(outstanding)}",
                    "Interest ₹${"%,.0f".format(interest)}",
                    Pink,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("This Week", fontWeight = FontWeight.Bold)

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusChip("Paid $paid", true)
                        StatusChip("Pending $pending", false)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onMembers, modifier = Modifier.weight(1f)) {
                    Text("Members")
                }

                Button(onClick = onSavings, modifier = Modifier.weight(1f)) {
                    Text("Savings")
                }

                Button(onClick = onLoans, modifier = Modifier.weight(1f)) {
                    Text("Loans")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onHistory, modifier = Modifier.weight(1f)) {
                    Text("History")
                }

                OutlinedButton(onClick = onExport, modifier = Modifier.weight(1f)) {
                    Text("Export")
                }
            }
        }

        item {
            Text(
                "Recent Transactions",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
        }

        if (tx.isEmpty()) {
            item {
                EmptyState("No transactions yet")
            }
        }

        items(tx.take(5)) {
            TransactionRow(it)
        }
    }
}

@Composable
fun MembersScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (MemberEntity) -> Unit
) {
    val members by vm.members(groupId).collectAsState(initial = emptyList())

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop(
                "Member Directory",
                onBack,
                "Add members with photos and details"
            )

            PrimaryButton("Add Member", onClick = onAdd)
        }

        if (members.isEmpty()) {
            item {
                EmptyState("No members added yet")
            }
        }

        items(members) { member ->
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color.White)
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MemberPhoto(member)

                    Spacer(Modifier.width(14.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            member.fullName,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black
                        )

                        Text("Phone: ${member.phone}", color = Color.Gray)
                        Text("Weekly: ₹${member.weeklyContribution}", color = Color.Gray)

                        Text(
                            member.address,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        TextButton(onClick = { onEdit(member) }) {
                            Text("Edit", color = Purple)
                        }

                        TextButton(onClick = { vm.deleteMember(member) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberPhoto(member: MemberEntity) {
    if (!member.photoUri.isNullOrBlank()) {
        AsyncImage(
            model = member.photoUri,
            contentDescription = "Member photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.LightGray)
        )
    } else {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Purple),
            contentAlignment = Alignment.Center
        ) {
            Text(
                member.fullName.take(1).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp
            )
        }
    }
}

@Composable
fun AddMemberScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit,
    show: suspend (String) -> Unit
) {
    MemberForm(
        title = "Add Member",
        button = "Save Member",
        initial = null,
        onBack = onBack
    ) { name, phone, address, weekly, photo ->
        vm.addMember(
            groupId,
            name,
            phone,
            address,
            weekly.toDoubleOrNull() ?: 0.0,
            photo.ifBlank { null }
        ) { }

        onBack()
    }
}

@Composable
fun EditMemberScreen(
    vm: MainViewModel,
    member: MemberEntity,
    onBack: () -> Unit
) {
    MemberForm(
        "Edit Member",
        "Update Member",
        member,
        onBack
    ) { name, phone, address, weekly, photo ->
        vm.updateMember(
            member.copy(
                fullName = name,
                phone = phone,
                address = address,
                weeklyContribution = weekly.toDoubleOrNull() ?: member.weeklyContribution,
                photoUri = photo.ifBlank { null }
            )
        ) {
            onBack()
        }
    }
}

@Composable
fun MemberForm(
    title: String,
    button: String,
    initial: MemberEntity?,
    onBack: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fullName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var weekly by remember { mutableStateOf(initial?.weeklyContribution?.toString() ?: "100") }
    var photo by remember { mutableStateOf(initial?.photoUri ?: "") }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop(title, onBack)
        }

        item {
            Field(name, "Full Name", onChange = { name = it })
        }

        item {
            Field(phone, "Phone Number", KeyboardType.Phone, onChange = { phone = it })
        }

        item {
            Field(address, "Address", onChange = { address = it })
        }

        item {
            Field(
                weekly,
                "Weekly Contribution",
                KeyboardType.Number,
                onChange = { weekly = it }
            )
        }

        item {
            Field(photo, "Photo URL / URI", onChange = { photo = it })
        }

        item {
            PrimaryButton(
                button,
                enabled = name.isNotBlank()
            ) {
                onSave(name, phone, address, weekly, photo)
            }
        }
    }
}

@Composable
fun SavingsScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit,
    show: suspend (String) -> Unit
) {
    val members by vm.members(groupId).collectAsState(initial = emptyList())
    val paidMap = remember { mutableStateMapOf<String, String>() }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop(
                "Weekly Savings",
                onBack,
                "Mark each member as Paid or Pending"
            )
        }

        if (members.isEmpty()) {
            item {
                EmptyState("Add members first to collect savings")
            }
        }

        items(members) { member ->
            val status = paidMap[member.memberId]

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MemberPhoto(member)

                        Spacer(Modifier.width(14.dp))

                        Column(Modifier.weight(1f)) {
                            Text(
                                member.fullName,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )

                            Text(
                                "Weekly Contribution: ₹${member.weeklyContribution}",
                                color = Color.Gray
                            )
                        }

                        when (status) {
                            "PAID" -> StatusChip("Paid ✓", true)
                            "PENDING" -> StatusChip("Pending", false)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    if (status == null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    vm.addSaving(
                                        groupId,
                                        member,
                                        member.weeklyContribution,
                                        true
                                    ) { message ->
                                        paidMap[member.memberId] = "PAID"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Success
                                )
                            ) {
                                Text("Paid", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    vm.addSaving(
                                        groupId,
                                        member,
                                        0.0,
                                        false
                                    ) { message ->
                                        paidMap[member.memberId] = "PENDING"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Pending", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                if (status == "PAID")
                                    Color(0xFFE8F5E9)
                                else
                                    Color(0xFFFFEBEE)
                            )
                        ) {
                            Text(
                                text =
                                    if (status == "PAID")
                                        "Savings recorded successfully"
                                    else
                                        "Marked as pending",
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 10.dp
                                ),
                                color =
                                    if (status == "PAID")
                                        Success
                                    else
                                        Color(0xFFC62828),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoansScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (LoanEntity) -> Unit
) {
    val loans by vm.loans(groupId).collectAsState(initial = emptyList())

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop(
                "Loan Tracker",
                onBack,
                "Track loans, repayments and outstanding balance"
            )

            PrimaryButton("New Loan", onClick = onAdd)
        }

        if (loans.isEmpty()) {
            item {
                EmptyState("No loans yet")
            }
        }

        items(loans) { loan ->
            Card(
                onClick = { onOpen(loan) },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row {
                        Text(
                            "Loan",
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            modifier = Modifier.weight(1f)
                        )

                        StatusChip(
                            if (loan.isPaid) "CLEARED" else "ACTIVE",
                            loan.isPaid
                        )
                    }

                    Text("Principal: ₹${"%,.0f".format(loan.principalAmount)}")
                    Text("Outstanding: ₹${"%,.0f".format(loan.outstandingBalance)}")

                    LinearProgressIndicator(
                        progress = {
                            ((loan.totalRepayable - loan.outstandingBalance) / loan.totalRepayable)
                                .toFloat()
                                .coerceIn(0f, 1f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
fun AddLoanScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit,
    show: suspend (String) -> Unit
) {
    val members by vm.members(groupId).collectAsState(initial = emptyList())

    var memberId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("2") }
    var months by remember { mutableStateOf("6") }

    val principal = amount.toDoubleOrNull() ?: 0.0
    val interestRate = rate.toDoubleOrNull() ?: 0.0
    val duration = months.toIntOrNull() ?: 0
    val simpleInterest = (principal * interestRate * duration) / 100.0

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop("Apply Loan", onBack)
        }

        item {
            Text("Select Member", fontWeight = FontWeight.Bold)

            members.forEach { member ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = memberId == member.memberId,
                        onClick = { memberId = member.memberId }
                    )

                    Text(member.fullName)
                }
            }
        }

        item {
            Field(
                amount,
                "Principal Amount",
                KeyboardType.Number,
                onChange = { amount = it }
            )
        }

        item {
            Field(
                rate,
                "Interest Rate (%)",
                KeyboardType.Decimal,
                onChange = { rate = it }
            )
        }

        item {
            Field(
                months,
                "Duration Months",
                KeyboardType.Number,
                onChange = { months = it }
            )
        }

        item {
            MetricCard(
                "LOAN ESTIMATE",
                "₹${"%,.0f".format(principal + simpleInterest)}",
                "Simple Interest: ₹${"%,.0f".format(simpleInterest)}"
            )
        }

        item {
            PrimaryButton(
                "Apply Now",
                enabled = memberId.isNotBlank() && principal > 0 && duration > 0
            ) {
                vm.addLoan(
                    groupId,
                    memberId,
                    principal,
                    interestRate,
                    duration
                ) { _, ok ->
                    if (ok) onBack()
                }
            }
        }
    }
}

@Composable
fun LoanDetailsScreen(
    vm: MainViewModel,
    groupId: String,
    loan: LoanEntity,
    onBack: () -> Unit,
    show: suspend (String) -> Unit
) {
    val repayments by vm.repayments(loan.loanId).collectAsState(initial = emptyList())
    var amount by remember { mutableStateOf("") }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppTop("Loan Details", onBack)

            MetricCard(
                "OUTSTANDING",
                "₹${"%,.0f".format(loan.outstandingBalance)}"
            )
        }

        if (!loan.isPaid) {
            item {
                Field(
                    amount,
                    "Repayment Amount",
                    KeyboardType.Number,
                    onChange = { amount = it }
                )

                Spacer(Modifier.height(10.dp))

                PrimaryButton("Pay") {
                    vm.addRepayment(
                        groupId,
                        loan,
                        amount.toDoubleOrNull() ?: 0.0
                    ) { _, ok ->
                        if (ok) onBack()
                    }
                }
            }
        }

        item {
            Text(
                "Repayment History",
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
        }

        if (repayments.isEmpty()) {
            item {
                EmptyState("No repayments yet")
            }
        }

        items(repayments) {
            Text(
                "₹${it.amount} • ${formatDate(it.date)}",
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

@Composable
fun HistoryScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit
) {
    val tx by vm.transactions(groupId).collectAsState(initial = emptyList())

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            AppTop("Transaction History", onBack)
        }

        if (tx.isEmpty()) {
            item {
                EmptyState("No transaction history yet")
            }
        }

        items(tx) {
            TransactionRow(it)
        }
    }
}

@Composable
fun TransactionRow(transaction: TransactionItem) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(Color.White)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        if (transaction.isPositive)
                            Color(0xFFE8F5E9)
                        else
                            Color(0xFFFFEBEE)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (transaction.isPositive) "+" else "-",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color =
                        if (transaction.isPositive)
                            Success
                        else
                            Color(0xFFC62828)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    transaction.title,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${transaction.memberName} • ${formatDate(transaction.date)}",
                    color = Color.Gray
                )
            }

            Text(
                "₹${"%,.0f".format(transaction.amount)}",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ExportScreen(
    vm: MainViewModel,
    groupId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val group by vm.group(groupId).collectAsState(initial = null)
    val savings by vm.totalSavings(groupId).collectAsState(initial = 0.0)
    val outstanding by vm.activeOutstanding(groupId).collectAsState(initial = 0.0)
    val interest by vm.interestEarned(groupId).collectAsState(initial = 0.0)
    val capital by vm.groupCapital(groupId).collectAsState(initial = 0.0)
    val transactions by vm.transactions(groupId).collectAsState(initial = emptyList())

    val text = vm.exportText(
        group,
        savings,
        outstanding,
        interest,
        capital,
        transactions
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp)
    ) {
        AppTop("Export Summary", onBack)

        Card(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(Color.White)
        ) {
            Text(
                text,
                Modifier.padding(16.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        PrimaryButton("Share on WhatsApp / Other Apps") {
            context.startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    },
                    "Share Summary"
                )
            )
        }
    }
}

@Composable
fun EmptyState(text: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(Color.White)
    ) {
        Text(
            text,
            color = Color.Gray,
            modifier = Modifier.padding(20.dp)
        )
    }
}