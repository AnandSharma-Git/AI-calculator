package com.example.calculator

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// --- Elegant Dark Design Theme Colors ---
val DarkBg = Color(0xFF1A1C1E)         // Soft slate black background
val PanelBg = Color(0xFF111318)        // Keypad area background
val LCDGradientStart = Color(0xFF1A1C1E) // Upper display background
val LCDGradientEnd = Color(0xFF111318)   // Lower display background
val PrimaryCyan = Color(0xFFD1E1FF)     // Soft blue primary accent
val DarkTeal = Color(0xFF004A77)        // Deep blue for operators
val AccentOrange = Color(0xFF43474E)    // Special/Action background (AC, MR, etc.)
val TextLight = Color(0xFFE2E2E6)       // Soft white light text
val TextMuted = Color(0xFFC4C6CF)       // Grey text
val KeyNumberBg = Color(0xFF1A1C1E)     // Numeric key background
val KeySpecialBg = Color(0xFF43474E)    // Action key background (Parentheses, etc.)
val BackspaceColor = Color(0xFFBA1A1A)  // Backspace red
val EqualTextCol = Color(0xFF00315C)    // Dark blue text for equal button
val AiInsightBg = Color(0xFF33495D)     // Steel-blue-grey AI insight card background

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()
    val isRadians by viewModel.isRadians.collectAsStateWithLifecycle()
    val memory by viewModel.memory.collectAsStateWithLifecycle()
    
    // UI Panels State
    var showScientific by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(0) } // 0 = History, 1 = AI Tutor

    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 650

    // Main Scaffold with dark theme background
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBg),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        if (isWideScreen) {
            // Wide Screen: Dual-Pane Canonical Layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(DarkBg)
            ) {
                // Left Pane: Scientific Calculator
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .padding(16.dp)
                ) {
                    // Brand Header (CalcAI Pro)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Calculator Logo",
                                tint = PrimaryCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "CalcAI Pro",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextLight
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PanelBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ELEGANT DARK MODE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryCyan,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    DisplayPanel(
                        expression = expression,
                        result = result,
                        isRadians = isRadians,
                        memory = memory,
                        onRadToggle = { viewModel.toggleAngleUnit() },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    CalculatorKeypad(
                        viewModel = viewModel,
                        showScientific = showScientific,
                        onToggleScientific = { showScientific = !showScientific },
                        modifier = Modifier.weight(2.2f)
                    )
                }

                // Divider line
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(PanelBg)
                )

                // Right Pane: History & AI Tutor Panel
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(PanelBg)
                ) {
                    TabRow(
                        selectedTabIndex = currentTab,
                        containerColor = PanelBg,
                        contentColor = PrimaryCyan,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[currentTab]),
                                color = PrimaryCyan
                            )
                        }
                    ) {
                        Tab(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            text = { Text("History", fontWeight = FontWeight.Bold, color = if (currentTab == 0) PrimaryCyan else TextMuted) },
                            icon = { Icon(Icons.Default.List, contentDescription = "History", tint = if (currentTab == 0) PrimaryCyan else TextMuted) }
                        )
                        Tab(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            text = { Text("AI Tutor", fontWeight = FontWeight.Bold, color = if (currentTab == 1) PrimaryCyan else TextMuted) },
                            icon = { Icon(Icons.Default.Star, contentDescription = "AI Tutor", tint = if (currentTab == 1) PrimaryCyan else TextMuted) }
                        )
                        Tab(
                            selected = currentTab == 2,
                            onClick = { currentTab = 2 },
                            text = { Text("Converter", fontWeight = FontWeight.Bold, color = if (currentTab == 2) PrimaryCyan else TextMuted) },
                            icon = { Icon(Icons.Default.Refresh, contentDescription = "Converter", tint = if (currentTab == 2) PrimaryCyan else TextMuted) }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (currentTab) {
                            0 -> HistoryPane(viewModel = viewModel)
                            1 -> AiTutorPane(viewModel = viewModel)
                            2 -> UnitConverterPane(viewModel = viewModel)
                        }
                    }
                }
            }
        } else {
            // Compact Mobile View: Stack Layout with expanding Bottom Drawer/TABS
            var showUtilityDrawer by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(DarkBg)
            ) {
                // Brand Header (CalcAI Pro)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Calculator Logo",
                            tint = PrimaryCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "CalcAI Pro",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextLight
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PanelBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ELEGANT DARK MODE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryCyan,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // LCD Display Area
                DisplayPanel(
                    expression = expression,
                    result = result,
                    isRadians = isRadians,
                    memory = memory,
                    onRadToggle = { viewModel.toggleAngleUnit() },
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )

                // Utility Control Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Floating button for History/AI
                    IconButton(
                        onClick = {
                            currentTab = 0
                            showUtilityDrawer = true
                        },
                        modifier = Modifier
                            .background(PanelBg, RoundedCornerShape(8.dp))
                            .testTag("history_panel_button")
                    ) {
                        Icon(Icons.Default.List, contentDescription = "History", tint = TextLight)
                    }

                    // Explain with AI button
                    Button(
                        onClick = {
                            viewModel.askGeminiToExplainCurrent()
                            currentTab = 1
                            showUtilityDrawer = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PanelBg,
                            contentColor = PrimaryCyan
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(start = 12.dp, top = 6.dp, end = 12.dp, bottom = 6.dp),
                        modifier = Modifier.testTag("ai_explain_button")
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "AI",
                            tint = PrimaryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Explain", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Converter button
                    IconButton(
                        onClick = {
                            currentTab = 2
                            showUtilityDrawer = true
                        },
                        modifier = Modifier
                            .background(PanelBg, RoundedCornerShape(8.dp))
                            .testTag("unit_converter_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Unit Converter", tint = PrimaryCyan)
                    }

                    // Ask AI Chat button
                    IconButton(
                        onClick = {
                            currentTab = 1
                            showUtilityDrawer = true
                        },
                        modifier = Modifier
                            .background(PanelBg, RoundedCornerShape(8.dp))
                            .testTag("ai_chat_button")
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Ask AI", tint = PrimaryCyan)
                    }
                }

                // Core Keypad (Calculator)
                CalculatorKeypad(
                    viewModel = viewModel,
                    showScientific = showScientific,
                    onToggleScientific = { showScientific = !showScientific },
                    modifier = Modifier
                        .weight(3.5f)
                        .fillMaxWidth()
                )
            }

            // Expanding Drawer Sheet for History & AI in Compact view
            if (showUtilityDrawer) {
                ModalBottomSheet(
                    onDismissRequest = { showUtilityDrawer = false },
                    containerColor = PanelBg,
                    dragHandle = { BottomSheetDefaults.DragHandle(color = TextMuted) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight(0.75f)
                            .fillMaxWidth()
                    ) {
                        TabRow(
                            selectedTabIndex = currentTab,
                            containerColor = PanelBg,
                            contentColor = PrimaryCyan,
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[currentTab]),
                                    color = PrimaryCyan
                                )
                            }
                        ) {
                            Tab(
                                selected = currentTab == 0,
                                onClick = { currentTab = 0 },
                                text = { Text("History", fontWeight = FontWeight.Bold, color = if (currentTab == 0) PrimaryCyan else TextMuted) },
                                icon = { Icon(Icons.Default.List, contentDescription = "History", tint = if (currentTab == 0) PrimaryCyan else TextMuted) }
                            )
                            Tab(
                                selected = currentTab == 1,
                                onClick = { currentTab = 1 },
                                text = { Text("AI Tutor", fontWeight = FontWeight.Bold, color = if (currentTab == 1) PrimaryCyan else TextMuted) },
                                icon = { Icon(Icons.Default.Star, contentDescription = "AI Tutor", tint = if (currentTab == 1) PrimaryCyan else TextMuted) }
                            )
                            Tab(
                                selected = currentTab == 2,
                                onClick = { currentTab = 2 },
                                text = { Text("Converter", fontWeight = FontWeight.Bold, color = if (currentTab == 2) PrimaryCyan else TextMuted) },
                                icon = { Icon(Icons.Default.Refresh, contentDescription = "Converter", tint = if (currentTab == 2) PrimaryCyan else TextMuted) }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            when (currentTab) {
                                0 -> HistoryPane(viewModel = viewModel)
                                1 -> AiTutorPane(viewModel = viewModel)
                                2 -> UnitConverterPane(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Display Panel (Premium Glowing LCD Look) ---
@Composable
fun DisplayPanel(
    expression: String,
    result: String,
    isRadians: Boolean,
    memory: Double,
    onRadToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = PrimaryCyan, spotColor = PrimaryCyan),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(LCDGradientStart, LCDGradientEnd)
                    )
                )
                .drawBehind {
                    // Accent indicator line on top
                    drawLine(
                        color = PrimaryCyan.copy(alpha = 0.6f),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 3.dp.toPx()
                    )
                }
                .padding(16.dp)
        ) {
            // Pill status indicators row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radians / Degrees pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PanelBg)
                        .clickable { onRadToggle() }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(PrimaryCyan)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRadians) "RAD" else "DEG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Memory pill
                if (memory != 0.0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AccentOrange.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "M = ${String.format("%.4f", memory).trimEnd('0').trimEnd('.')}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentOrange,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Calculation and output content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomEnd),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top level mathematical input formula
                Text(
                    text = expression.ifEmpty { "0" },
                    fontSize = if (expression.length > 20) 18.sp else 24.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Right,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_display_expression"),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                // Secondary evaluated output indicator
                Text(
                    text = result.ifEmpty { "" },
                    fontSize = if (result.length > 12) 36.sp else 54.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Right,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_display_result"),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// --- Keypad Orchestrator ---
@Composable
fun CalculatorKeypad(
    viewModel: CalculatorViewModel,
    showScientific: Boolean,
    onToggleScientific: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                color = PanelBg,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .padding(top = 24.dp, start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Quick Action Memory & Toggle Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Scientific toggle key
            KeypadButton(
                text = "Scientific",
                bg = if (showScientific) PrimaryCyan.copy(alpha = 0.2f) else KeySpecialBg,
                textColor = if (showScientific) PrimaryCyan else TextLight,
                onClick = onToggleScientific,
                modifier = Modifier.weight(1.5f),
                cornerRadius = 12.dp,
                icon = {
                    Text(
                        text = if (showScientific) "▲" else "▼",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (showScientific) PrimaryCyan else TextLight
                    )
                }
            )

            KeypadButton(text = "MC", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.memoryClear() }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
            KeypadButton(text = "MR", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.memoryRecall() }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
            KeypadButton(text = "M+", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.memoryAdd() }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
            KeypadButton(text = "M-", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.memorySubtract() }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
        }

        // Scientific functions keypad panel
        AnimatedVisibility(
            visible = showScientific,
            modifier = if (showScientific) Modifier.weight(3f) else Modifier,
            enter = expandVertically(animationSpec = spring()) + fadeIn(),
            exit = shrinkVertically(animationSpec = spring()) + fadeOut()
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sci Row 1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeypadButton(text = "sin", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("sin(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "cos", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("cos(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "tan", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("tan(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "sqrt", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("sqrt(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "π", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("π") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                }
                // Sci Row 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeypadButton(text = "asin", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("asin(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "acos", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("acos(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "atan", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("atan(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "cbrt", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("cbrt(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "e", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("e") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                }
                // Sci Row 3
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KeypadButton(text = "ln", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("ln(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "log", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("log(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "abs", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("abs(") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "^", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("^") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                    KeypadButton(text = "!", bg = KeyNumberBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("!") }, cornerRadius = 12.dp, modifier = Modifier.weight(1f))
                }
            }
        }

        // Main Core Keypad
        Column(
            modifier = Modifier.weight(5f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeypadButton(text = "AC", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.clearExpression() }, modifier = Modifier.weight(1.2f))
                KeypadButton(text = "(", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("(") }, modifier = Modifier.weight(1f))
                KeypadButton(text = ")", bg = KeySpecialBg, textColor = PrimaryCyan, onClick = { viewModel.appendExpression(")") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "÷", bg = DarkTeal, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("÷") }, modifier = Modifier.weight(1f))
            }
            // Row 2
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeypadButton(text = "7", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("7") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "8", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("8") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "9", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("9") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "×", bg = DarkTeal, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("×") }, modifier = Modifier.weight(1f))
            }
            // Row 3
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeypadButton(text = "4", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("4") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "5", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("5") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "6", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("6") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "−", bg = DarkTeal, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("−") }, modifier = Modifier.weight(1f))
            }
            // Row 4
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeypadButton(text = "1", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("1") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "2", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("2") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "3", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("3") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "+", bg = DarkTeal, textColor = PrimaryCyan, onClick = { viewModel.appendExpression("+") }, modifier = Modifier.weight(1f))
            }
            // Row 5
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KeypadButton(text = "0", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression("0") }, modifier = Modifier.weight(1.5f))
                KeypadButton(text = ".", bg = KeyNumberBg, textColor = TextLight, onClick = { viewModel.appendExpression(".") }, modifier = Modifier.weight(1f))
                KeypadButton(text = "⌫", bg = KeyNumberBg, textColor = BackspaceColor, onClick = { viewModel.deleteLastChar() }, modifier = Modifier.weight(1f), testTag = "backspace_button")
                KeypadButton(text = "=", bg = PrimaryCyan, textColor = EqualTextCol, onClick = { viewModel.evaluate() }, modifier = Modifier.weight(1.5f), testTag = "equals_button")
            }
        }
    }
}

// --- Keypad Button Template ---
@Composable
fun RowScope.KeypadButton(
    text: String,
    bg: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 24.dp,
    testTag: String? = null,
    icon: @Composable (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .clickable { onClick() }
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                fontSize = if (text.length > 5) 12.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

// --- History Pane ---
@Composable
fun HistoryPane(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val history by viewModel.historyList.collectAsStateWithLifecycle(initialValue = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Past Calculations",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            if (history.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.clearHistory() },
                    colors = ButtonDefaults.textButtonColors(contentColor = AccentOrange)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear History", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear All", fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.List,
                        contentDescription = "Empty History",
                        tint = TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "No calculations yet",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { entry ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = KeyNumberBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectHistoryEntry(entry) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.expression,
                                    fontSize = 15.sp,
                                    color = TextLight,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "= ${entry.result}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryCyan,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteHistoryEntry(entry.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete entry",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- AI Tutor Pane ---
@Composable
fun AiTutorPane(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val aiResponse by viewModel.aiResponse.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val aiSuggestedExpression by viewModel.aiSuggestedExpression.collectAsStateWithLifecycle()

    var questionText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Alert dialog on AI errors
    if (aiError != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissAiError() },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissAiError() }) {
                    Text("OK", color = PrimaryCyan)
                }
            },
            title = { Text("AI Assistant Error", color = TextLight) },
            text = { Text(aiError ?: "", color = TextMuted) },
            containerColor = PanelBg
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "AI Math Assistant",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryCyan
        )
        Text(
            text = "Describe any word problem, or ask for math formula explanations.",
            fontSize = 12.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(12.dp))

        // AI Conversation Display Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(AiInsightBg)
                .padding(12.dp)
        ) {
            if (aiLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = PrimaryCyan)
                        Text(
                            text = "Analyzing with Gemini AI...",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else if (aiResponse == null) {
                // Empty state or quick suggested math prompts
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "AI Magic",
                        tint = PrimaryCyan.copy(alpha = 0.5f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Ask anything math-related!",
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Quick Prompts list
                    Text(
                        text = "Or tap a quick template below:",
                        color = TextMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    val templates = listOf(
                        "Area of an ellipse with axes 5 and 3",
                        "Calculate hypotenuse: base=12, height=5",
                        "Explain compound interest formula step-by-step",
                        "What is Euler's constant value and usage?"
                    )
                    templates.forEach { prompt ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    questionText = prompt
                                    viewModel.askGeminiGeneral(prompt)
                                },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = PanelBg)
                        ) {
                            Text(
                                text = prompt,
                                fontSize = 12.sp,
                                color = TextLight,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            } else {
                // AI Response Text Panel
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = aiResponse ?: "",
                            color = TextLight,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                    }

                    // Formula suggested by AI
                    if (aiSuggestedExpression != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = PanelBg),
                            border = CardDefaults.outlinedCardBorder(enabled = true).copy(
                                brush = Brush.linearGradient(listOf(PrimaryCyan, DarkTeal))
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Suggested Equation", fontSize = 11.sp, color = PrimaryCyan, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = aiSuggestedExpression ?: "",
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = TextLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { viewModel.loadSuggestedExpression(aiSuggestedExpression ?: "") },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("Load", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkBg)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AI Question Input Panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                placeholder = { Text("Ask mathematical questions...", color = TextMuted, fontSize = 13.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryCyan,
                    unfocusedBorderColor = KeyNumberBg,
                    focusedContainerColor = PanelBg,
                    unfocusedContainerColor = PanelBg,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_input_text"),
                maxLines = 2,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (questionText.isNotBlank()) {
                        viewModel.askGeminiGeneral(questionText)
                        keyboardController?.hide()
                    }
                })
            )

            IconButton(
                onClick = {
                    if (questionText.isNotBlank()) {
                        viewModel.askGeminiGeneral(questionText)
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .background(PrimaryCyan, RoundedCornerShape(10.dp))
                    .size(48.dp)
                    .testTag("ai_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = DarkBg)
            }
        }
    }
}

@Composable
fun UnitConverterPane(
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ConversionCategory.LENGTH) }
    var inputValue by remember { mutableStateOf("1") }
    
    // Selectors
    var lengthFrom by remember { mutableStateOf(LengthUnit.METER) }
    var lengthTo by remember { mutableStateOf(LengthUnit.KILOMETER) }
    
    var tempFrom by remember { mutableStateOf(TemperatureUnit.CELSIUS) }
    var tempTo by remember { mutableStateOf(TemperatureUnit.FAHRENHEIT) }
    
    var currencyFrom by remember { mutableStateOf(CurrencyUnit.USD) }
    var currencyTo by remember { mutableStateOf(CurrencyUnit.EUR) }

    // Fetch currency rates from ViewModel
    val currencyRates by viewModel.currencyRates.collectAsStateWithLifecycle()
    val ratesLoading by viewModel.ratesLoading.collectAsStateWithLifecycle()
    val ratesError by viewModel.ratesError.collectAsStateWithLifecycle()
    val calculatorResult by viewModel.result.collectAsStateWithLifecycle()
    val calculatorExpression by viewModel.expression.collectAsStateWithLifecycle()

    // Calculated converted value
    val convertedResultStr by remember(selectedCategory, inputValue, lengthFrom, lengthTo, tempFrom, tempTo, currencyFrom, currencyTo, currencyRates) {
        derivedStateOf {
            val numValue = inputValue.toDoubleOrNull() ?: 0.0
            val convertedVal = when (selectedCategory) {
                ConversionCategory.LENGTH -> UnitConverterHelper.convertLength(numValue, lengthFrom, lengthTo)
                ConversionCategory.TEMPERATURE -> UnitConverterHelper.convertTemperature(numValue, tempFrom, tempTo)
                ConversionCategory.CURRENCY -> UnitConverterHelper.convertCurrency(numValue, currencyFrom, currencyTo, currencyRates)
            }
            if (convertedVal.isNaN()) {
                "0"
            } else {
                // Beautifully formatted up to 6 decimal places, remove redundant trailing zeros
                String.format(java.util.Locale.US, "%.6f", convertedVal).trimEnd('0').trimEnd('.')
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Unit Converter",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryCyan
        )
        
        // Category selector buttons (elevated chips)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConversionCategory.values().forEach { category ->
                val isSelected = selectedCategory == category
                Button(
                    onClick = { selectedCategory = category },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) PrimaryCyan else KeySpecialBg,
                        contentColor = if (isSelected) EqualTextCol else TextLight
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    val icon = when (category) {
                        ConversionCategory.LENGTH -> "📏"
                        ConversionCategory.TEMPERATURE -> "🌡️"
                        ConversionCategory.CURRENCY -> "💱"
                    }
                    Text(
                        text = "$icon ${category.name.lowercase().capitalize(java.util.Locale.US)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // Value Input Row
        OutlinedTextField(
            value = inputValue,
            onValueChange = { newValue ->
                // Allow only numbers and optional single dot
                if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*\$"))) {
                    inputValue = newValue
                }
            },
            label = { Text("Input Value", color = TextMuted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryCyan,
                unfocusedBorderColor = KeyNumberBg,
                focusedContainerColor = PanelBg,
                unfocusedContainerColor = PanelBg,
                focusedTextColor = TextLight,
                unfocusedTextColor = TextLight
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("converter_input_value"),
            keyboardOptions = KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            trailingIcon = {
                if (inputValue.isNotEmpty()) {
                    IconButton(onClick = { inputValue = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear input", tint = TextMuted)
                    }
                }
            }
        )

        // Dropdown Pickers for From & To units
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("From", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                UnitSelector(
                    category = selectedCategory,
                    selectedUnit = when (selectedCategory) {
                        ConversionCategory.LENGTH -> lengthFrom
                        ConversionCategory.TEMPERATURE -> tempFrom
                        ConversionCategory.CURRENCY -> currencyFrom
                    },
                    onUnitSelected = { unit ->
                        when (selectedCategory) {
                            ConversionCategory.LENGTH -> lengthFrom = unit as LengthUnit
                            ConversionCategory.TEMPERATURE -> tempFrom = unit as TemperatureUnit
                            ConversionCategory.CURRENCY -> currencyFrom = unit as CurrencyUnit
                        }
                    },
                    testTagPrefix = "from"
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("To", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                UnitSelector(
                    category = selectedCategory,
                    selectedUnit = when (selectedCategory) {
                        ConversionCategory.LENGTH -> lengthTo
                        ConversionCategory.TEMPERATURE -> tempTo
                        ConversionCategory.CURRENCY -> currencyTo
                    },
                    onUnitSelected = { unit ->
                        when (selectedCategory) {
                            ConversionCategory.LENGTH -> lengthTo = unit as LengthUnit
                            ConversionCategory.TEMPERATURE -> tempTo = unit as TemperatureUnit
                            ConversionCategory.CURRENCY -> currencyTo = unit as CurrencyUnit
                        }
                    },
                    testTagPrefix = "to"
                )
            }
        }

        // Quick Integration Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Copy from Calculator button
            Button(
                onClick = {
                    val calcValue = when {
                        calculatorResult.isNotEmpty() && !calculatorResult.startsWith("Error") && calculatorResult != "NaN" && calculatorResult != "Infinity" -> calculatorResult
                        calculatorExpression.isNotEmpty() && calculatorExpression.matches(Regex("^-?\\d*\\.?\\d*\$")) -> calculatorExpression
                        else -> "0"
                    }
                    if (calcValue.isNotEmpty()) {
                        inputValue = calcValue
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KeySpecialBg,
                    contentColor = TextLight
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("use_calc_result_button")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Use Calculator Result", tint = PrimaryCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Use Calc Result", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            // Send to Calculator button
            Button(
                onClick = {
                    if (convertedResultStr.isNotEmpty()) {
                        viewModel.appendToExpression(convertedResultStr)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = KeySpecialBg,
                    contentColor = TextLight
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("insert_to_calc_button")
            ) {
                Text("Insert to Calc", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = "Insert to Calculator", tint = PrimaryCyan, modifier = Modifier.size(16.dp))
            }
        }

        // Conversion Result display card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = AiInsightBg),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CONVERTED RESULT",
                    fontSize = 11.sp,
                    color = PrimaryCyan,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$convertedResultStr ${
                        when (selectedCategory) {
                            ConversionCategory.LENGTH -> lengthTo.symbol
                            ConversionCategory.TEMPERATURE -> tempTo.symbol
                            ConversionCategory.CURRENCY -> currencyTo.code
                        }
                    }",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${inputValue.ifEmpty { "0" }} ${
                        when (selectedCategory) {
                            ConversionCategory.LENGTH -> lengthFrom.displayName
                            ConversionCategory.TEMPERATURE -> tempFrom.displayName
                            ConversionCategory.CURRENCY -> currencyFrom.displayName
                        }
                    } = $convertedResultStr ${
                        when (selectedCategory) {
                            ConversionCategory.LENGTH -> lengthTo.displayName
                            ConversionCategory.TEMPERATURE -> tempTo.displayName
                            ConversionCategory.CURRENCY -> currencyTo.displayName
                        }
                    }",
                    fontSize = 12.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Currency-specific Live Rates status
        if (selectedCategory == ConversionCategory.CURRENCY) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PanelBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Live green bullet point
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (ratesError == null && currencyRates.isNotEmpty()) Color(0xFF00FFCC) else Color(0xFFFF9F1C))
                        )
                        Text(
                            text = if (ratesLoading) "Fetching Live Rates..." else if (ratesError != null) "Using Offline Rates" else "Live Rates Active",
                            fontSize = 11.sp,
                            color = TextLight,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    IconButton(
                        onClick = { viewModel.fetchCurrencyRates() },
                        enabled = !ratesLoading,
                        modifier = Modifier.size(36.dp)
                    ) {
                        if (ratesLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PrimaryCyan, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Currency Rates", tint = PrimaryCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            if (ratesError != null && !ratesLoading) {
                Text(
                    text = ratesError ?: "",
                    fontSize = 10.sp,
                    color = BackspaceColor,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
fun UnitSelector(
    category: ConversionCategory,
    selectedUnit: ConvertibleUnit,
    onUnitSelected: (ConvertibleUnit) -> Unit,
    testTagPrefix: String
) {
    var expanded by remember { mutableStateOf(false) }

    val units: List<ConvertibleUnit> = when (category) {
        ConversionCategory.LENGTH -> LengthUnit.values().toList()
        ConversionCategory.TEMPERATURE -> TemperatureUnit.values().toList()
        ConversionCategory.CURRENCY -> CurrencyUnit.values().toList()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(KeySpecialBg)
            .clickable { expanded = true }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("${testTagPrefix}_unit_selector")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${selectedUnit.symbol} (${selectedUnit.code})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextLight
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Dropdown indicator",
                tint = PrimaryCyan
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(PanelBg)
                .fillMaxWidth(0.4f)
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${unit.displayName} (${unit.code})",
                            color = if (unit.code == selectedUnit.code) PrimaryCyan else TextLight,
                            fontSize = 13.sp
                        )
                    },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}
