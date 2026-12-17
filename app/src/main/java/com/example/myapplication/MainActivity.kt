package com.example.myapplication // ВАШ ПАКЕТ

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.rememberLazyListState

// Цвета
val DarkGreenBg = Color(0xFF0D1A14)
val CardGreenBg = Color(0xFF32572B)
val GoldText = Color(0xFFE6B866)
val WaterColor = Color(0xFF1976D2)
val FertilizerColor = Color(0xFFF57C00)
val ButtonGreen = Color(0xFF4CAF50)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { }
                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                PlantApp()
            }
        }
    }
}

fun formatPotVolume(liters: Float): String {
    return DecimalFormat("0.##", DecimalFormatSymbols(Locale.getDefault())).format(liters.toDouble())
}

fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val fileName = "plant_img_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)
        val outputStream = FileOutputStream(file)
        inputStream?.use { input -> outputStream.use { output -> input.copyTo(output) } }
        file.absolutePath
    } catch (e: Exception) { e.printStackTrace(); null }
}

@Composable
fun PlantApp(viewModel: PlantViewModel = viewModel()) {
    val context = LocalContext.current
    val currentRoomId by viewModel.currentRoomId.collectAsState()

    // Сидирование каталога из 100 видов при первом запуске
    LaunchedEffect(Unit) {
        SpeciesDatabaseSeeder.seed(AppDatabase.getDatabase(context), context)
    }

    Box(modifier = Modifier.fillMaxSize().background(DarkGreenBg)) {
        if (currentRoomId == null) RoomsScreen(viewModel) else PlantFeedScreen(viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomsScreen(viewModel: PlantViewModel) {
    val rooms by viewModel.rooms.collectAsState()
    var showAddRoomDialog by remember { mutableStateOf(false) }

    // ИСПРАВЛЕНО: statusBarsPadding защищает от наложения на системные часы
    Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(16.dp))
        Text("Персональный агроном", color = GoldText, fontSize = 24.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Мои комнаты", color = Color.White.copy(alpha = 0.75f), fontSize = 20.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            for (room in rooms) {
                RoomButton(room = room, onClick = { viewModel.selectRoom(room.id) })
            }
            Box(
                modifier = Modifier.size(150.dp).clip(RoundedCornerShape(50.dp))
                    .background(CardGreenBg.copy(alpha = 0.5f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50.dp))
                    .clickable { showAddRoomDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Room", tint = GoldText, modifier = Modifier.size(48.dp))
            }
        }
    }

    if (showAddRoomDialog) {
        var roomName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddRoomDialog = false },
            title = { Text("Новая комната") },
            text = { OutlinedTextField(value = roomName, onValueChange = { roomName = it }, label = { Text("Название") }) },
            confirmButton = { TextButton(onClick = { if (roomName.isNotBlank()) { viewModel.addRoom(roomName); showAddRoomDialog = false } }) { Text("Создать") } },
            dismissButton = { TextButton(onClick = { showAddRoomDialog = false }) { Text("Отмена") } }
        )
    }
}

@Composable
fun RoomButton(room: RoomEntity, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(150.dp).clip(RoundedCornerShape(50.dp))
            .background(CardGreenBg.copy(alpha = 0.57f))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(room.name, color = GoldText, fontSize = 18.sp, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center)
    }
}

@Composable
fun PlantFeedScreen(viewModel: PlantViewModel) {
    val plants by viewModel.currentPlants.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var plantToDelete by remember { mutableStateOf<PlantEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (plants.isEmpty()) {
            Text("В этой комнате пока нет растений.\nНажмите +, чтобы добавить.", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center))
        } else {
            val pagerState = rememberPagerState(pageCount = { plants.size })
            VerticalPager(state = pagerState, modifier = Modifier.fillMaxSize(), key = { plants[it].id }) { page ->
                PlantCardContainer(plant = plants[page], viewModel = viewModel, onDeleteClick = { plantToDelete = plants[page] })
            }
        }

        // ИСПРАВЛЕНО: statusBarsPadding отодвигает кнопку "Назад" от системных часов
        IconButton(
            onClick = { viewModel.selectRoom(null) },
            modifier = Modifier.statusBarsPadding().padding(16.dp).align(Alignment.TopStart)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }

        // ИСПРАВЛЕНО: navigationBarsPadding поднимает кнопку "+" над системными кнопками навигации
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = GoldText,
            modifier = Modifier.navigationBarsPadding().align(Alignment.BottomEnd).padding(24.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Add Plant") }

        if (showAddDialog) {
            AddPlantDialog(
                viewModel = viewModel,
                onDismiss = { showAddDialog = false },
                onAdd = { name, speciesId, imagePath, age, potVolume, date ->
                    viewModel.addPlant(name, speciesId, imagePath, age, potVolume, date)
                    showAddDialog = false
                }
            )
        }

        if (plantToDelete != null) {
            AlertDialog(
                onDismissRequest = { plantToDelete = null },
                title = { Text("Удалить?") },
                text = { Text("Вы уверены, что хотите удалить ${plantToDelete?.name}?") },
                confirmButton = { TextButton(onClick = { plantToDelete?.let { viewModel.deletePlant(it) }; plantToDelete = null }, colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)) { Text("Удалить") } },
                dismissButton = { TextButton(onClick = { plantToDelete = null }) { Text("Отмена") } }
            )
        }
    }
}

@Composable
fun PlantCardContainer(plant: PlantEntity, viewModel: PlantViewModel, onDeleteClick: () -> Unit) {
    val horizontalPagerState = rememberPagerState(pageCount = { 2 })

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(state = horizontalPagerState, modifier = Modifier.weight(1f)) { page ->
            if (page == 0) {
                PlantMainCard(
                    plant = plant,
                    viewModel = viewModel,
                    onWaterClick = { viewModel.updatePlant(plant.copy(waterLevel = 1.0f, lastWatered = System.currentTimeMillis())) },
                    onFertilizeClick = { viewModel.updatePlant(plant.copy(fertilizerLevel = 1.0f, lastFertilized = System.currentTimeMillis())) },
                    onDeleteClick = onDeleteClick
                )
            } else {
                PlantInfoCard(plant = plant, viewModel = viewModel)
            }
        }

        // Индикаторы внизу
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(2) { iteration ->
                Box(modifier = Modifier.padding(horizontal = 6.dp).clip(CircleShape)
                    .background(if (horizontalPagerState.currentPage == iteration) GoldText else Color.Gray)
                    .size(10.dp))
            }
        }
    }
}

@Composable
fun PlantMainCard(plant: PlantEntity, viewModel: PlantViewModel = viewModel(), onWaterClick: () -> Unit, onFertilizeClick: () -> Unit, onDeleteClick: () -> Unit) {
    val context = LocalContext.current
    val profile = viewModel.getSpeciesProfileForPlant(plant)
    val seasonMultiplier = getSeasonMultiplier()
    val waterRate = profile.waterRate * seasonMultiplier

    val waterHoursPassed = (System.currentTimeMillis() - plant.lastWatered).toFloat() / (1000f * 60f * 60f)
    val fertilizerHoursPassed = (System.currentTimeMillis() - plant.lastFertilized).toFloat() / (1000f * 60f * 60f)
    val actualWaterLevel = max(0f, plant.waterLevel - (waterHoursPassed * waterRate))
    val actualFertilizerLevel = max(0f, plant.fertilizerLevel - (fertilizerHoursPassed * profile.fertilizerRate))

    // Количество воды для полива: объем горшка (л -> см³) * норма воды на 1 см³ почвы вида
    val waterNormMl = profile.waterNormMl(plant.potVolumeLiters)
    val waterToAddMl = (waterNormMl * (1f - actualWaterLevel)).coerceAtLeast(0f).roundToInt()
    val potVolumeText = formatPotVolume(plant.potVolumeLiters)

    LaunchedEffect(actualWaterLevel, actualFertilizerLevel) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            if (actualWaterLevel < 0.1f && plant.waterLevel > 0.1f) {
                NotificationHelper.showNotification(context, "Пора полить!", "Полей меня, ${plant.name}!")
            }
            if (actualFertilizerLevel < 0.1f && plant.fertilizerLevel > 0.1f) {
                NotificationHelper.showNotification(context, "Пора удобрить!", "Удобри меня, ${plant.name}!")
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f).clip(RoundedCornerShape(32.dp))
                .background(CardGreenBg).border(2.dp, Color(0xFF5A8B6A), RoundedCornerShape(32.dp)).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(48.dp))
                Text(
                    text = plant.name,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = GoldText,
                    fontSize = 32.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White.copy(alpha = 0.7f))
                }
            }

            Text(text = "${getSeasonName()}: расход воды x$seasonMultiplier", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF8FB996)), contentAlignment = Alignment.Center) {
                if (plant.imageUri != null) {
                    AsyncImage(model = ImageRequest.Builder(LocalContext.current).data(plant.imageUri).crossfade(true).build(), contentDescription = "Фото", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(text = "Нет фото", color = Color.DarkGray, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                // Шкала воды с количеством, которое нужно долить
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text("Вода", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (actualWaterLevel >= 0.999f) "Полив не требуется" else "Долить: $waterToAddMl мл",
                        color = if (actualWaterLevel >= 0.999f) Color(0xFF8BC34A) else Color(0xFF64B5F6),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                CustomProgressBar(progress = actualWaterLevel, color = WaterColor)
                Text(
                    text = "Объём горшка: $potVolumeText л · Норма: ${waterNormMl.roundToInt()} мл",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 3.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Простая шкала подкормки без указания количества
                Text("Подкормка", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                CustomProgressBar(progress = actualFertilizerLevel, color = FertilizerColor)
            }
            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ActionButton(text = "Полить", onClick = onWaterClick)
                ActionButton(text = "Подкормить", onClick = onFertilizeClick)
            }
        }
    }
}

@Composable
fun PlantInfoCard(plant: PlantEntity, viewModel: PlantViewModel) {
    val profile = viewModel.getSpeciesProfileForPlant(plant)
    val speciesList by viewModel.species.collectAsState()
    val speciesEntity = speciesList.firstOrNull { it.id == plant.speciesId }
    val currentTime = System.currentTimeMillis()
    val oneMonthInMillis = 30L * 24 * 60 * 60 * 1000

    val monthsSinceCreatedAt = ((currentTime - plant.createdAt) / oneMonthInMillis).toInt()
    val actualCurrentAge = plant.ageInMonths + monthsSinceCreatedAt

    val intervalMonths = if (actualCurrentAge < profile.youngAgeThresholdMonths) {
        profile.youngRepottingIntervalMonths
    } else {
        profile.matureRepottingIntervalMonths
    }

    val nextRepottingDate = plant.lastRepottingDate + (intervalMonths * oneMonthInMillis)
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    val formattedNextDate = dateFormat.format(Date(nextRepottingDate))
    val isOverdue = currentTime > nextRepottingDate

    val tips = listOf(
        "Совет: Протирайте листья влажной тканью, чтобы убрать пыль.",
        "Совет: Не ставьте растения прямо под кондиционер.",
        "Совет: Рыхлите почву для доступа кислорода к корням.",
        "Совет: Пересаживайте растения весной."
    )
    var currentTipIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            currentTipIndex = (currentTipIndex + 1) % tips.size
        }
    }

    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f) // Держим тот же размер, что и главная карточка
                .clip(RoundedCornerShape(32.dp))
                .background(CardGreenBg)
                .border(2.dp, Color(0xFF5A8B6A), RoundedCornerShape(32.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(start = 20.dp, top = 20.dp, end = 28.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            Text(
                text = "Уход за ${plant.name}",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = GoldText,
                fontSize = 24.sp, // Уменьшили шрифт на 4sp для компактности
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // ДЕТАЛЬНАЯ ИНФОРМАЦИЯ ОБ УХОДЕ (из каталога 100 видов)
            speciesEntity?.let { species ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Происхождение: ${species.origin ?: "—"}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Семейство: ${species.family ?: "—"}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Объём горшка: ${formatPotVolume(plant.potVolumeLiters)} л (${(plant.potVolumeLiters * 1000f).roundToInt()} см³)",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Норма полива: ${profile.waterNormMl(plant.potVolumeLiters).roundToInt()} мл",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CareInfoChip(label = "Свет", value = species.light ?: "—")
                        CareInfoChip(label = "Влажность", value = species.humidity ?: "—")
                        CareInfoChip(label = "Температура", value = species.temp ?: "—")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CareInfoChip(label = "Полив", value = species.water ?: "—")
                        CareInfoChip(label = "Почва", value = species.soil ?: "—")
                        CareInfoChip(label = "Сложность", value = species.difficulty ?: "—")
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Токсичность: ${if (species.pet_safe) "Безопасно для животных" else species.toxicity ?: "—"}",
                        color = if (species.pet_safe) Color(0xFF4CAF50) else Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    species.tip?.let { tip ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "💡 $tip",
                            color = GoldText.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Блок Советов
            Box(
                modifier = Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(16.dp))
                    .background(DarkGreenBg.copy(alpha = 0.5f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)).padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = tips[currentTipIndex], color = Color.White, textAlign = TextAlign.Center, fontSize = 14.sp)
            }

            // ВСТРОЕННЫЙ КАЛЕНДАРЬ (Занимает оставшееся пространство)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkGreenBg.copy(alpha = 0.5f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Последняя пересадка", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                    Text(dateFormat.format(Date(plant.lastRepottingDate)), color = GoldText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    CalendarGrid(repottingDate = plant.lastRepottingDate)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isOverdue) "ПОРА ПЕРЕСАЖИВАТЬ! (${formattedNextDate})" else "Следующая: $formattedNextDate",
                        color = if (isOverdue) Color.Red else GoldText,
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
                    )
                    Text("Возраст: ${actualCurrentAge / 12} г. ${actualCurrentAge % 12} мес.", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                }
            }

            // КНОПКА БЫСТРОЙ ПЕРЕСАДКИ
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    viewModel.updatePlant(
                        plant.copy(
                            lastRepottingDate = now,
                            ageInMonths = actualCurrentAge,
                            createdAt = now
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ButtonGreen),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 12.dp) // Фиксированная высота, чтобы не сплющивалась
            ) {
                Text("Я пересадил сегодня", color = Color.White, fontSize = 15.sp)
            }
            }

            CareScrollbar(
                scrollState = scrollState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(top = 24.dp, bottom = 24.dp, end = 6.dp)
            )
        }
    }
}

@Composable
fun CareScrollbar(scrollState: ScrollState, modifier: Modifier = Modifier) {
    if (scrollState.maxValue <= 0) return

    Canvas(modifier = modifier.width(6.dp).fillMaxHeight()) {
        val radius = size.width / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.08f),
            cornerRadius = CornerRadius(radius, radius)
        )

        val viewport = scrollState.viewportSize.toFloat().coerceAtLeast(1f)
        val contentHeight = viewport + scrollState.maxValue
        val thumbHeight = (size.height * viewport / contentHeight)
            .coerceAtLeast(size.width * 2f)
            .coerceAtMost(size.height)
        val progress = scrollState.value.toFloat() / scrollState.maxValue
        val thumbTop = (size.height - thumbHeight) * progress

        drawRoundRect(
            color = GoldText.copy(alpha = 0.8f),
            topLeft = Offset(0f, thumbTop),
            size = Size(size.width, thumbHeight),
            cornerRadius = CornerRadius(radius, radius)
        )
    }
}

// КАСТОМНЫЙ КАЛЕНДАРЬ
@Composable
fun CalendarGrid(repottingDate: Long) {
    var displayMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var displayYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }

    val calendar = Calendar.getInstance()
    val todayCalendar = Calendar.getInstance()

    val repotCalendar = Calendar.getInstance().apply { timeInMillis = repottingDate }
    val isRepotInDisplayedMonth = repotCalendar.get(Calendar.MONTH) == displayMonth && repotCalendar.get(Calendar.YEAR) == displayYear
    val repotDay = repotCalendar.get(Calendar.DAY_OF_MONTH)

    calendar.set(Calendar.YEAR, displayYear)
    calendar.set(Calendar.MONTH, displayMonth)
    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1
    val maxDays = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

    val monthFormatter = SimpleDateFormat("LLLL yyyy", Locale.getDefault())
    val monthName = monthFormatter.format(calendar.time).replaceFirstChar { it.uppercase() }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                if (displayMonth == 0) { displayMonth = 11; displayYear-- } else { displayMonth-- }
            }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Prev", tint = GoldText)
            }

            Text(monthName, color = GoldText, fontWeight = FontWeight.Bold, fontSize = 13.sp, textAlign = TextAlign.Center)

            IconButton(onClick = {
                if (displayMonth == 11) { displayMonth = 0; displayYear++ } else { displayMonth++ }
            }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next", tint = GoldText)
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach {
                Text(it, color = Color.Gray, fontSize = 9.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
        Spacer(modifier = Modifier.height(2.dp))

        var dayCounter = 1
        val offset = if (firstDayOfWeek == 0) 6 else firstDayOfWeek - 1
        val LightGreen = Color(0xFF8BC34A)

        for (week in 0..5) {
            if (dayCounter > maxDays) break
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                for (dayOfWeek in 0..6) {
                    if ((week == 0 && dayOfWeek < offset) || dayCounter > maxDays) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val isRepotDay = isRepotInDisplayedMonth && dayCounter == repotDay
                        val isToday = todayCalendar.get(Calendar.YEAR) == displayYear &&
                                todayCalendar.get(Calendar.MONTH) == displayMonth &&
                                todayCalendar.get(Calendar.DAY_OF_MONTH) == dayCounter

                        val backgroundColor = when {
                            isRepotDay -> LightGreen
                            isToday -> Color.White.copy(alpha = 0.2f)
                            else -> Color.Transparent
                        }
                        val textColor = when {
                            isRepotDay -> DarkGreenBg
                            isToday -> GoldText
                            else -> Color.White
                        }

                        val borderStroke = if (isToday && !isRepotDay) BorderStroke(1.dp, GoldText) else null

                        Box(
                            modifier = Modifier.weight(1f).aspectRatio(1f).padding(1.dp)
                                .clip(CircleShape)
                                .background(backgroundColor)
                                .then(if (borderStroke != null) Modifier.border(borderStroke, CircleShape) else Modifier),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayCounter.toString(),
                                color = textColor,
                                fontSize = 9.sp,
                                fontWeight = if (isRepotDay || isToday) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        dayCounter++
                    }
                }
            }
        }
    }
}

// ДИАЛОГ ДОБАВЛЕНИЯ
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantDialog(
    viewModel: PlantViewModel,
    onDismiss: () -> Unit,
    onAdd: (String, Int?, String?, Int, Float, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedImagePath by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    var ageText by remember { mutableStateOf("") }
    var potVolumeText by remember { mutableStateOf("") }
    var selectedDateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var selectedSpeciesId by remember { mutableStateOf<Int?>(null) }

    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { selectedImagePath = saveImageToInternalStorage(context, it) }
    }

    val speciesList by viewModel.species.collectAsState()
    val filteredSpecies = speciesList.filter {
        searchText.isEmpty() ||
            it.name_ru.contains(searchText, ignoreCase = true) ||
            it.name_en.contains(searchText, ignoreCase = true) ||
            (it.scientific_name != null && it.scientific_name!!.contains(searchText, ignoreCase = true))
    }

    val parsedAge = ageText.toIntOrNull()
    val isAgeValid = parsedAge != null && parsedAge > 0
    val parsedPotVolume = potVolumeText.replace(',', '.').toFloatOrNull()
    val isPotVolumeValid = parsedPotVolume != null && parsedPotVolume > 0f

    val selectableDates = remember {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= System.currentTimeMillis()
            }
            override fun isSelectableYear(year: Int): Boolean {
                return year <= Calendar.getInstance().get(Calendar.YEAR)
            }
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = selectedDateMillis,
        selectableDates = selectableDates
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новое растение") },
        text = {
            Column {
                // Название (ручной ввод или выбор из каталога)
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Название растения") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Поиск в каталоге из 100 видов
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Поиск в каталоге видов") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Список подходящих видов
                if (filteredSpecies.isNotEmpty()) {
                    Text(
                        text = if (searchText.isBlank()) "Все виды (${filteredSpecies.size}):" else "Найдено видов: ${filteredSpecies.size}:",
                        color = Color(0xFF333333),
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                    // Белый фон списка видов
                    val listState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp, max = 260.dp)
                            .background(Color.White)
                            .border(1.dp, Color(0xFFCCCCCC))
                            .clip(RoundedCornerShape(8.dp))
                            .verticalScroll(listState),
                    ) {
                        filteredSpecies.forEach { species ->
                            val isSelected = selectedSpeciesId == species.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp, horizontal = 10.dp)
                                    .background(
                                        if (isSelected) Color(0xFFE0E0E0)
                                        else Color.White
                                    )
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        name = species.name_ru
                                        selectedSpeciesId = species.id
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = species.name_ru,
                                    color = Color.Black,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = species.scientific_name ?: "",
                                    color = Color(0xFF666666),
                                    fontSize = 11.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                } else if (searchText.isNotBlank()) {
                    Text(
                        text = "Виды не найдены. Введите название вручную.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ageText,
                    onValueChange = { if (it.all { char -> char.isDigit() }) ageText = it },
                    label = { Text("Текущий возраст (в месяцах)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = ageText.isNotEmpty() && !isAgeValid,
                    supportingText = {
                        if (ageText.isNotEmpty() && !isAgeValid) Text("Введите корректный возраст (больше 0)", color = MaterialTheme.colorScheme.error)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = potVolumeText,
                    onValueChange = { input ->
                        var separatorUsed = false
                        val filtered = input.filter { char ->
                            when {
                                char.isDigit() -> true
                                (char == '.' || char == ',') && !separatorUsed -> {
                                    separatorUsed = true
                                    true
                                }
                                else -> false
                            }
                        }
                        potVolumeText = filtered
                    },
                    label = { Text("Объём горшка (л)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = potVolumeText.isNotEmpty() && !isPotVolumeValid,
                    supportingText = {
                        if (potVolumeText.isNotEmpty() && !isPotVolumeValid) {
                            Text("Введите корректный объем горшка (больше 0)", color = MaterialTheme.colorScheme.error)
                        } else {
                            Text("1 л = 1000 см³ почвы")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = dateFormat.format(Date(selectedDateMillis)),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Дата последней пересадки") },
                    trailingIcon = { IconButton(onClick = { showDatePicker = true }) { Icon(Icons.Default.DateRange, contentDescription = "Pick Date") } },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = { imagePickerLauncher.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedImagePath == null) "Выбрать фото" else "Фото выбрано!")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank() && parsedAge != null && parsedPotVolume != null) {
                        onAdd(name, selectedSpeciesId, selectedImagePath, parsedAge, parsedPotVolume, selectedDateMillis)
                    }
                },
                enabled = name.isNotBlank() && isAgeValid && isPotVolumeValid
            ) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = { datePickerState.selectedDateMillis?.let { selectedDateMillis = it }; showDatePicker = false }) { Text("ОК") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Отмена") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
fun CustomProgressBar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1E3A2F))) {
        Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(progress).clip(RoundedCornerShape(6.dp)).background(color))
    }
}

@Composable
fun ActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = ButtonGreen),
        shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) { Text(text = text, color = Color.White, fontSize = 14.sp) }
}

@Composable
fun RowScope.CareInfoChip(label: String, value: String) {
    Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, textAlign = TextAlign.Center)
        Text(text = value, color = Color.White, fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}