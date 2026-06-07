package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.util.*

// Navigation Destinations
sealed class Screen(val route: String, val title: String, val icon: ImageVector, val tag: String) {
    object Dashboard : Screen("dashboard", "Overview", Icons.Default.Dashboard, "nav_dashboard")
    object Transactions : Screen("tx_history", "Ledger", Icons.Default.ReceiptLong, "nav_transactions")
    object BudgetsToGoals : Screen("budgets_goals", "Budgets", Icons.Default.Savings, "nav_budgets")
    object RemindersAlerts : Screen("bills", "Bills", Icons.Default.NotificationsActive, "nav_reminders")
    object Profiles : Screen("profiles", "Family", Icons.Default.People, "nav_profiles")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFlowApp(
    viewModel: HomeFlowViewModel = viewModel()
) {
    val navController = rememberNavController()
    val activeUser by viewModel.activeUser.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val unreadAlertsCount = notifications.count { !it.isRead }

    var expandedProfileMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "HomeFlow Logo Icon",
                                tint = Color.Black,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "HomeFlow",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    // Profile Switcher dropdown indicator
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { expandedProfileMenu = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = activeUser.avatarEmoji,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = activeUser.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeUser.role,
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Switch profile dropdown",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = expandedProfileMenu,
                            onDismissRequest = { expandedProfileMenu = false }
                        ) {
                            Text(
                                text = "Switch Active User",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            HorizontalDivider()
                            FamilyMember.members.forEach { member ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(member.avatarEmoji, modifier = Modifier.padding(end = 8.dp), fontSize = 18.sp)
                                            Column {
                                                Text(member.name, fontWeight = FontWeight.SemiBold)
                                                Text(member.role, fontSize = 10.sp, color = Color.Gray)
                                            }
                                        }
                                    },
                                    onClick = {
                                        viewModel.selectActiveUser(member)
                                        expandedProfileMenu = false
                                    },
                                    modifier = Modifier.testTag("switch_user_${member.name.lowercase()}")
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            HomeFlowBottomNavigation(navController = navController, unreadAlertsCount = unreadAlertsCount)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(viewModel = viewModel)
            }
            composable(Screen.Transactions.route) {
                TransactionsScreen(viewModel = viewModel)
            }
            composable(Screen.BudgetsToGoals.route) {
                BudgetsToGoalsScreen(viewModel = viewModel)
            }
            composable(Screen.RemindersAlerts.route) {
                RemindersAndAlertsScreen(viewModel = viewModel)
            }
            composable(Screen.Profiles.route) {
                ProfilesScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HomeFlowBottomNavigation(navController: NavHostController, unreadAlertsCount: Int) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navigationItems = listOf(
        Screen.Dashboard,
        Screen.Transactions,
        Screen.BudgetsToGoals,
        Screen.RemindersAlerts,
        Screen.Profiles
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        navigationItems.forEach { screen ->
            val isSelected = currentRoute == screen.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    BadgedBox(badge = {
                        if (screen == Screen.RemindersAlerts && unreadAlertsCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ) {
                                Text(text = unreadAlertsCount.toString(), fontSize = 10.sp)
                            }
                        }
                    }) {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = "${screen.title} Navigation Icon"
                        )
                    }
                },
                label = {
                    Text(
                        text = screen.title,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                ),
                modifier = Modifier.testTag(screen.tag)
            )
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(viewModel: HomeFlowViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val reminders by viewModel.billReminders.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()

    // Filter dashboard metrics by selecting members
    val filterMemberId by viewModel.filterMemberId.collectAsState()

    // Filter transactions based on selection (0 = ALL, 1..4 = individual member)
    val filteredTx = if (filterMemberId == 0) {
        transactions
    } else {
        transactions.filter { it.memberId == filterMemberId }
    }

    // Calculations
    val totalInflow = filteredTx.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalOutflow = filteredTx.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val familyBalance = totalInflow - totalOutflow

    val categorySpent = filteredTx.filter { it.type == "EXPENSE" }
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val recentTransactions = filteredTx.take(4)
    val unpaidBills = reminders.filter { !it.isPaid }.take(2)

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Shared / Individual Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome back, ${activeUser.name}! ${activeUser.avatarEmoji}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Here's the financial snapshot.",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
            }
        }

        // Shared Ledger Segmented Picker
        SegmentedMemberPicker(
            selectedId = filterMemberId,
            onSelected = { viewModel.setFilterMemberId(it) }
        )

        // Custom High-Fidelity Ledger Card
        FamilyLedgerCard(
            balance = familyBalance,
            inflow = totalInflow,
            outflow = totalOutflow,
            filterScopeName = if (filterMemberId == 0) "Family Shared Total" else "${FamilyMember.getById(filterMemberId).name}'s Ledger"
        )

        // Visual Analytics Row: Category Donut Chart
        if (categorySpent.isNotEmpty()) {
            CategoryDonutChartCard(categorySpent = categorySpent)
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.PieChart,
                        contentDescription = "Empty graph icon",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No recorded expenses yet",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Expenses logged on the ledger will generate an analytics breakdown.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Upcoming Unpaid Bill Reminders Quick peek
        if (unpaidBills.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Due Bills Reminder",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${reminders.count { !it.isPaid }} pending",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                unpaidBills.forEach { bill ->
                    BillReminderItem(
                        bill = bill,
                        onPayClick = { viewModel.payBill(bill.id) },
                        viewModel = viewModel
                    )
                }
            }
        }

        // Recent Transaction Activity Overview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Family Activity",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (recentTransactions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                recentTransactions.forEach { tx ->
                    TransactionRow(transaction = tx, viewModel = viewModel, onDelete = {
                        viewModel.deleteTransaction(tx)
                    })
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No recent transactions found.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// SEGMENTED MEMBER LEDGER FILTER PICKER (FOR SHARED MANAGMENT)
// -------------------------------------------------------------
@Composable
fun SegmentedMemberPicker(selectedId: Int, onSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Option 0: ALL
        FilterChip(
            selected = selectedId == 0,
            onClick = { onSelected(0) },
            label = { Text("Shared Ledger 🏠") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = Color.Black
            ),
            modifier = Modifier.testTag("filter_all_ledger")
        )

        // Custom Profile Options
        FamilyMember.members.forEach { m ->
            FilterChip(
                selected = selectedId == m.id,
                onClick = { onSelected(m.id) },
                label = { Text("${m.avatarEmoji} ${m.name}") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(android.graphics.Color.parseColor(m.colorHex)),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("filter_ledger_${m.name.lowercase()}")
            )
        }
    }
}

// -------------------------------------------------------------
// PREMIUM GLOWING FAMILY CARD
// -------------------------------------------------------------
@Composable
fun FamilyLedgerCard(balance: Double, inflow: Double, outflow: Double, filterScopeName: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("family_ledger_card")
            .border(1.dp, Color(0xFF262626), RoundedCornerShape(24.dp)), // border border-neutral-800
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    // Elegant dark gradient background (from-[#1C1B1F] to-[#121212])
                    val gradient = Brush.linearGradient(
                        colors = listOf(ElegantDarkCard, Color(0xFF141416)),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                    drawRect(brush = gradient)
                }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = filterScopeName,
                    color = TextNeutral400,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Active Account",
                        color = TextNeutral100,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "$${String.format("%,.2f", balance)}",
                color = if (balance >= 0) EmeraldAccent400 else RoseAccent500,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = "Current Monthly Balance",
                color = TextNeutral500,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Inflow Stats
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(EmeraldAccent400.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = "Arrow trending up",
                            tint = EmeraldAccent400,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = "Total Inflow", color = TextNeutral500, fontSize = 10.sp)
                        Text(text = "+$${String.format("%,.2f", inflow)}", color = EmeraldAccent400, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Outflow Stats
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(RoseAccent500.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = "Arrow trending down",
                            tint = RoseAccent500,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = "Total Outflow", color = TextNeutral500, fontSize = 10.sp)
                        Text(text = "-$${String.format("%,.2f", outflow)}", color = RoseAccent500, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// CUSTOM ANALYTICS PIE / DONUT CANVAS CHART CARD
// -------------------------------------------------------------
@Composable
fun CategoryDonutChartCard(categorySpent: Map<String, Double>) {
    val totalSpent = categorySpent.values.sum()
    if (totalSpent <= 0) return

    val colorsMap = mapOf(
        "Groceries" to Color(0xFFE57373),
        "Utilities" to Color(0xFF4FC3F7),
        "Entertainment" to Color(0xFFBA68C8),
        "Education" to Color(0xFFFFD54F),
        "Healthcare" to Color(0xFF81C784),
        "Rent" to Color(0xFFFFB74D),
        "Shopping" to Color(0xFFF06292),
        "Savings" to Color(0xFF4DB6AC),
        "Other" to Color(0xFFA1887F)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("analytics_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Monthly Spending Category Breakdown",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left dynamic Canvas donut drawing
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(100.dp)) {
                        var startAngle = -90f
                        categorySpent.forEach { (cat, amount) ->
                            val sweepAngle = ((amount / totalSpent) * 360).toFloat()
                            val color = colorsMap[cat] ?: Color.LightGray
                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = 16f, cap = StrokeCap.Round),
                                size = Size(size.width, size.height)
                            )
                            startAngle += sweepAngle
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Total Out",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "\$${String.format("%.0f", totalSpent)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Right Category Legend List
                Column(
                    modifier = Modifier.weight(1.3f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categorySpent.entries.sortedByDescending { it.value }.take(5).forEach { (cat, amount) ->
                        val percent = (amount / totalSpent) * 100
                        val color = colorsMap[cat] ?: Color.LightGray
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${percent.toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. TRANSACTIONS SCREEN
// ==========================================
@Composable
fun TransactionsScreen(viewModel: HomeFlowViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val filterMemberId by viewModel.filterMemberId.collectAsState()
    val activeUser by viewModel.activeUser.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Groceries", "Utilities", "Entertainment", "Education", "Healthcare", "Rent", "Shopping", "Savings", "Other")

    // Dynamic filtrations
    val runningList = transactions.filter {
        // search filter
        (it.description.contains(searchQuery, ignoreCase = true) || it.category.contains(searchQuery, ignoreCase = true)) &&
        // profiles ledger filter
        (filterMemberId == 0 || it.memberId == filterMemberId) &&
        // Category selection filter
        (selectedCategoryFilter == "All" || it.category == selectedCategoryFilter)
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Floating Action Add icon") },
                text = { Text("Log Transaction") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.Black,
                modifier = Modifier.testTag("add_transaction_btn")
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Screen title
            Text(
                text = "Family Financial Ledger",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Search textfield
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_ledger_field"),
                placeholder = { Text("Search transactions...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Magnifying glass search icon") },
                shape = RoundedCornerShape(24.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // Member filter bar inside Transaction screen
            SegmentedMemberPicker(
                selectedId = filterMemberId,
                onSelected = { viewModel.setFilterMemberId(it) }
            )

            // Horizontal sliding category filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat,
                        onClick = { selectedCategoryFilter = cat },
                        label = { Text(cat) },
                        modifier = Modifier.testTag("category_chip_$cat")
                    )
                }
            }

            // Results List
            if (runningList.isNotEmpty()) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(runningList, key = { it.id }) { tx ->
                        TransactionRow(
                            transaction = tx,
                            viewModel = viewModel,
                            onDelete = { viewModel.deleteTransaction(tx) }
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = "Empty state sand-clock icon",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No matching transactions found",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try clearing search filters or add a new transaction.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }

    // Modal Add Transaction dialog details
    if (showAddDialog) {
        AddTransactionDialog(
            viewModel = viewModel,
            onDismiss = { showAddDialog = false }
        )
    }
}

// -------------------------------------------------------------
// TRANSACTION ROW COMPONENT
// -------------------------------------------------------------
@Composable
fun TransactionRow(
    transaction: Transaction,
    viewModel: HomeFlowViewModel,
    onDelete: () -> Unit
) {
    val member = FamilyMember.getById(transaction.memberId)
    val isOutflow = transaction.type == "EXPENSE"

    val categoryColor = when (transaction.category) {
        "Groceries" -> Color(0xFF81C784)
        "Utilities" -> Color(0xFF4FC3F7)
        "Entertainment" -> Color(0xFFBA68C8)
        "Education" -> Color(0xFFFFD54F)
        "Shopping" -> Color(0xFFF06292)
        "Healthcare" -> Color(0xFFE57373)
        "Rent" -> Color(0xFFFFB74D)
        "Savings" -> Color(0xFF4DB6AC)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_item_card_${transaction.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Leading Member Bubble Emoji & Category indicator accent
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, categoryColor, RoundedCornerShape(12.dp))
                    .background(Color(android.graphics.Color.parseColor(member.colorHex)).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = member.avatarEmoji, fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Body Columns
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(categoryColor.copy(alpha = 0.15f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = transaction.category,
                            color = categoryColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Logged by ${member.name}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Value Amount
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isOutflow) "-" else "+"}\$${String.format("%.2f", transaction.amount)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOutflow) Color(0xFFFF5252) else Color(0xFF00E676)
                )
                Text(
                    text = viewModel.formatDate(transaction.timestamp),
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Delete trigger
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete item on ledger",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// -------------------------------------------------------------
// ADD NEW TRANSACTION DIALOG FORM
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    viewModel: HomeFlowViewModel,
    onDismiss: () -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("EXPENSE") } // or "INCOME"
    var category by remember { mutableStateOf("Groceries") }
    var description by remember { mutableStateOf("") }
    
    val activeUser by viewModel.activeUser.collectAsState()
    var selectedMemberId by remember { mutableStateOf(activeUser.id) }

    val categories = listOf("Groceries", "Utilities", "Entertainment", "Education", "Healthcare", "Rent", "Shopping", "Savings", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Log Family Transaction 📝",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Type Toggle (Expense vs Income)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { type = "EXPENSE" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("type_btn_expense"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "EXPENSE") Color(0xFFFF5252) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (type == "EXPENSE") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Expense 📉")
                    }
                    Button(
                        onClick = { type = "INCOME" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("type_btn_income"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (type == "INCOME") Color(0xFF00E676) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (type == "INCOME") Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Income 📈")
                    }
                }

                // Amount text input
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_input_amount"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("e.g. Costco weekly groceries") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_input_desc"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Category selection dropdown
                Text(text = "Category", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("form_chip_$cat")
                        )
                    }
                }

                // Assigned Family Member
                Text(text = "Who is logged?", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FamilyMember.members.forEach { m ->
                        FilterChip(
                            selected = selectedMemberId == m.id,
                            onClick = { selectedMemberId = m.id },
                            label = { Text("${m.avatarEmoji} ${m.name}") },
                            modifier = Modifier.testTag("form_member_chip_${m.name.lowercase()}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Actions buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull() ?: 0.0
                            if (amt > 0 && description.isNotBlank()) {
                                viewModel.addTransaction(
                                    amount = amt,
                                    type = type,
                                    category = category,
                                    description = description,
                                    memberId = selectedMemberId
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("submit_tx_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black)
                    ) {
                        Text("Log Entry")
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. BUDGETS & SAVINGS GOALS SCREEN
// ==========================================
@Composable
fun BudgetsToGoalsScreen(viewModel: HomeFlowViewModel) {
    val budgets by viewModel.budgets.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val goals by viewModel.goals.collectAsState()

    var showBudgetDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    
    // Deposit state
    var selectedGoalForDeposit by remember { mutableStateOf<SavingsGoal?>(null) }

    val scrollState = rememberScrollState()

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Group budgets column
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Shared Budgets",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = { showBudgetDialog = true },
                    modifier = Modifier.testTag("add_budget_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Set customized budget icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Budget list progress bars
            if (budgets.isNotEmpty()) {
                budgets.forEach { b ->
                    val totalSpent = transactions
                        .filter { it.category == b.category && it.type == "EXPENSE" }
                        .sumOf { it.amount }

                    val ratio = totalSpent / b.limitAmount
                    val progressColor = when {
                        ratio >= 1.0 -> Color(0xFFFF5252) // Over budget (crimson red)
                        ratio >= 0.8 -> Color(0xFFFFB74D) // Nearing (amber gold)
                        else -> MaterialTheme.colorScheme.primary // Safe (mint green)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(b.category, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { viewModel.removeCategoryBudget(b.category) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Delete this budget constraint",
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Linear Progress Bar
                            LinearProgressIndicator(
                                progress = { ratio.toFloat().coerceAtMost(1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = progressColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "\$${String.format("%.2f", totalSpent)} spent",
                                    fontSize = 11.sp,
                                    color = if (ratio >= 1.0) Color(0xFFFF5252) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Cap: \$${String.format("%.0f", b.limitAmount)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No category budgets set. Tap '+' to create.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Savings Goals column
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shared Savings Milestones 🎯",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(
                    onClick = { showGoalDialog = true },
                    modifier = Modifier.testTag("add_goal_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Create savings goal icon",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Goals list
            if (goals.isNotEmpty()) {
                goals.forEach { g ->
                    val ratio = (g.currentAmount / g.targetAmount).toFloat().coerceIn(0f, 1f)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = g.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(text = "Target Date: ${viewModel.formatDate(g.targetDate)}", fontSize = 10.sp, color = Color.Gray)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    // Piggy Bank Deposit Action
                                    IconButton(
                                        onClick = { selectedGoalForDeposit = g },
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f), CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Savings,
                                            contentDescription = "Save money towards target",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    // Remove Action
                                    IconButton(
                                        onClick = { viewModel.deleteSavingsGoal(g) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Cancel target mapping",
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            // Horizontal progression bar
                            Box(modifier = Modifier.fillMaxWidth()) {
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp)),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Saved \$${String.format("%.0f", g.currentAmount)} of \$${String.format("%.0f", g.targetAmount)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${(ratio * 100).toInt()}% Done",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No milestones configured yet. Tap '+' to create savings project.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Modal Add Budget dialog
    if (showBudgetDialog) {
        AddBudgetDialog(
            viewModel = viewModel,
            onDismiss = { showBudgetDialog = false }
        )
    }

    // Modal Add Goal dialog
    if (showGoalDialog) {
        AddGoalDialog(
            viewModel = viewModel,
            onDismiss = { showGoalDialog = false }
        )
    }

    // Modal Deposit Drawer Trigger
    selectedGoalForDeposit?.let { goal ->
        GoalDepositDialog(
            goal = goal,
            viewModel = viewModel,
            onDismiss = { selectedGoalForDeposit = null }
        )
    }
}

// -------------------------------------------------------------
// ADD BUDGET DIALOG
// -------------------------------------------------------------
@Composable
fun AddBudgetDialog(viewModel: HomeFlowViewModel, onDismiss: () -> Unit) {
    var category by remember { mutableStateOf("Groceries") }
    var capacityStr by remember { mutableStateOf("") }

    val categories = listOf("Groceries", "Utilities", "Entertainment", "Education", "Healthcare", "Rent", "Shopping", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Configure Monthly Budget 📊",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                // Category Selection Picker
                Text("Select Category", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("budget_form_chip_$cat")
                        )
                    }
                }

                // Capacity text input
                OutlinedTextField(
                    value = capacityStr,
                    onValueChange = { capacityStr = it },
                    label = { Text("Monthly Allowance Limit ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_input_amount"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            val limit = capacityStr.toDoubleOrNull() ?: 0.0
                            if (limit > 0) {
                                viewModel.updateCategoryBudget(category, limit)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("submit_budget_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.Black)
                    ) {
                        Text("Set Limit")
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADD GOAL DIALOG
// -------------------------------------------------------------
@Composable
fun AddGoalDialog(viewModel: HomeFlowViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("") }
    var startingStr by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Establish Savings Milestone 🎯",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Savings Goal Name") },
                    placeholder = { Text("e.g. Children Smart TV 📺") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_input_name"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it },
                    label = { Text("Target Goal Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_input_target"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = startingStr,
                    onValueChange = { startingStr = it },
                    label = { Text("Starting Deposit Balance ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_input_starting"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            val target = targetStr.toDoubleOrNull() ?: 0.0
                            val current = startingStr.toDoubleOrNull() ?: 0.0
                            if (name.isNotBlank() && target > 0) {
                                viewModel.addSavingsGoal(name, target, current)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("submit_goal_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black)
                    ) {
                        Text("Create Target")
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// GOAL DEPOSIT QUICK FORM
// -------------------------------------------------------------
@Composable
fun GoalDepositDialog(goal: SavingsGoal, viewModel: HomeFlowViewModel, onDismiss: () -> Unit) {
    var depositStr by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Deposit Savings to ${goal.name} 🐷",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                OutlinedTextField(
                    value = depositStr,
                    onValueChange = { depositStr = it },
                    label = { Text("Allocation Deposit Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("deposit_input_amount"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            val amt = depositStr.toDoubleOrNull() ?: 0.0
                            if (amt > 0) {
                                viewModel.depositToSavings(goal.id, amt)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("submit_deposit_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black)
                    ) {
                        Text("Piggy-Bank Deposit")
                    }
                }
            }
        }
    }
}


// ==========================================
// 4. REMINDERS & ALERTS SCREEN
// ==========================================
@Composable
fun RemindersAndAlertsScreen(viewModel: HomeFlowViewModel) {
    val reminders by viewModel.billReminders.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var showBillDialog by remember { mutableStateOf(false) }

    val pendingBills = reminders.filter { !it.isPaid }
    val settledBills = reminders.filter { it.isPaid }

    val scrollState = rememberScrollState()

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showBillDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add bill reminder icon") },
                text = { Text("Schedule Bill") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.Black,
                modifier = Modifier.testTag("add_bill_btn")
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Unpaid pending bills title
            Text(
                text = "Unpaid Family Bills",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (pendingBills.isNotEmpty()) {
                pendingBills.forEach { bill ->
                    BillReminderItem(
                        bill = bill,
                        onPayClick = { viewModel.payBill(bill.id) },
                        viewModel = viewModel
                    )
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No outstanding family bills! 🌴", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }

            // Settled bills segment
            if (settledBills.isNotEmpty()) {
                Text(
                    text = "Settled Bills",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )

                settledBills.forEach { bill ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Paid icon indicator",
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bill.title, textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Settled by ${FamilyMember.getById(bill.memberId).name}", fontSize = 10.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("\$${String.format("%.2f", bill.amount)}", fontSize = 13.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.removeBillReminder(bill) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Clear resolved bill history", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Notifications & Alerts System-wide Logs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Family Alerts & Logs 🔔",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = { viewModel.clearNotifications() }) {
                        Text("Clear All", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (notifications.isNotEmpty()) {
                notifications.forEach { notif ->
                    val colorAccent = when (notif.type) {
                        "WARNING" -> Color(0xFFFFB74D)
                        "SUCCESS" -> Color(0xFF81C784)
                        else -> MaterialTheme.colorScheme.primary
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.markNotificationAsRead(notif.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isRead) MaterialTheme.colorScheme.surface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    if (!notif.isRead) {
                                        // Highlight unread notifications with Left vertical brand line
                                        drawLine(
                                            color = colorAccent,
                                            start = Offset(0f, 0f),
                                            end = Offset(0f, size.height),
                                            strokeWidth = 10f
                                        )
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(colorAccent.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                val logIcon = when (notif.type) {
                                    "WARNING" -> Icons.Default.WarningAmber
                                    "SUCCESS" -> Icons.Default.Check
                                    else -> Icons.Default.Notifications
                                }
                                Icon(logIcon, contentDescription = "Log priority tag icon", tint = colorAccent, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(notif.content, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                Text(
                                    text = viewModel.formatDate(notif.timestamp),
                                    fontSize = 8.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No notifications or system logs.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showBillDialog) {
        AddBillDialog(
            viewModel = viewModel,
            onDismiss = { showBillDialog = false }
        )
    }
}

// -------------------------------------------------------------
// COMPONENT BILL REMINDER ITEM ROW
// -------------------------------------------------------------
@Composable
fun BillReminderItem(
    bill: BillReminder,
    onPayClick: () -> Unit,
    viewModel: HomeFlowViewModel
) {
    val assigned = FamilyMember.getById(bill.memberId)
    val now = System.currentTimeMillis()
    val isOverdue = bill.dueDate < now && !bill.isPaid

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bill_item_card_${bill.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isOverdue) Color(0xFFFF5252).copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = "Event calendar icon",
                    tint = if (isOverdue) Color(0xFFFF5252) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(bill.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Assigned: ${assigned.avatarEmoji} ${assigned.name}",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "• Due ${viewModel.formatDate(bill.dueDate)}",
                        fontSize = 10.sp,
                        color = if (isOverdue) Color(0xFFFF5252) else Color.Gray,
                        fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "\$${String.format("%.2f", bill.amount)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Pay bill button trigger
                Button(
                    onClick = onPayClick,
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("pay_bill_btn_${bill.id}"),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOverdue) Color(0xFFFF5252) else MaterialTheme.colorScheme.primary,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Pay Now", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADD BILL DIALOG FORM
// -------------------------------------------------------------
@Composable
fun AddBillDialog(viewModel: HomeFlowViewModel, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var capacityStr by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Groceries") }
    
    val activeUser by viewModel.activeUser.collectAsState()
    var selectedMemberId by remember { mutableStateOf(activeUser.id) }

    val categories = listOf("Groceries", "Utilities", "Entertainment", "Education", "Healthcare", "Rent", "Shopping", "Other")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Schedule Family Bill Reminder 📋",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Bill Identifier Title") },
                    placeholder = { Text("e.g. Gas & Energy utility ⚡") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_input_title"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = capacityStr,
                    onValueChange = { capacityStr = it },
                    label = { Text("Bill Cost Amount ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bill_input_amount"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                // Category Selection Picker
                Text("Select Category", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("bill_form_chip_$cat")
                        )
                    }
                }

                // Assigned picker
                Text("Assigned Member to pay", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FamilyMember.members.forEach { m ->
                        FilterChip(
                            selected = selectedMemberId == m.id,
                            onClick = { selectedMemberId = m.id },
                            label = { Text("${m.avatarEmoji} ${m.name}") },
                            modifier = Modifier.testTag("bill_member_chip_${m.name.lowercase()}")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            val limit = capacityStr.toDoubleOrNull() ?: 0.0
                            if (limit > 0 && title.isNotBlank()) {
                                // Default payment deadline scheduled for 5 days from now
                                val daysAhead = 5
                                val duedate = System.currentTimeMillis() + (daysAhead * 24 * 60 * 60 * 1000L)
                                viewModel.addBillReminder(title, limit, duedate, category, selectedMemberId)
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("submit_bill_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black)
                    ) {
                        Text("Schedule Reminder")
                    }
                }
            }
        }
    }
}


// ==========================================
// 5. PROFILES SCREEN
// ==========================================
@Composable
fun ProfilesScreen(viewModel: HomeFlowViewModel) {
    val transactions by viewModel.transactions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Family Profiles & Limits",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(FamilyMember.members) { m ->
                // Calculate month spending logged by this specific member
                val totalSpent = transactions
                    .filter { it.memberId == m.id && it.type == "EXPENSE" }
                    .sumOf { it.amount }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_card_${m.name.lowercase()}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Avatar emoji container
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(m.colorHex))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(m.avatarEmoji, fontSize = 28.sp)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    text = "Role: ${m.role}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (m.role == "Parent") "Admin Access" else "Limits Enforced",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Spend Cap for Children
                        if (m.role == "Child") {
                            val ratio = (totalSpent / m.spendingLimit).toFloat()
                            val limitColor = if (ratio >= 1.0f) Color(0xFFFF5252) else MaterialTheme.colorScheme.secondary

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Monthly Spending Allowance Cap",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                    Text(
                                        text = "Spent \$${String.format("%.2f", totalSpent)} of \$${m.spendingLimit}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = limitColor
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { ratio.coerceAtMost(1.0f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = limitColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )

                                if (ratio >= 1.0f) {
                                    Text(
                                        text = "⚠️ Limit overrun occurred! Parents have received security alerts.",
                                        fontSize = 9.sp,
                                        color = Color(0xFFFF5252),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        } else {
                            // Parents cumulative spent
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Cumulative payments logged this month", fontSize = 11.sp, color = Color.Gray)
                                Text("\$${String.format("%.2f", totalSpent)}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
