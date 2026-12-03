package com.example.fitgo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF316BFF)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FitGoApp() }
    }
}
private enum class Tab(val title:String,val icon:String) {
    HOME("Главная","⌂"), EXERCISES("Упражнения","▣"), STATS("Статистика","◔"), TRAINER("Тренер","?")
}
private data class WorkoutItem(val name:String,val info:String,val time:String,val details:String)
private data class Tip(val title:String,val body:String)
private data class Design(val title:String,val image:Int,val desc:String)

private val exercises = listOf(
    WorkoutItem("Планка","Укрепление мышц корпуса","5 минут","Встаньте в упор на предплечья. Держите спину ровно, напрягите пресс и спокойно дышите."),
    WorkoutItem("Приседания","Ноги и ягодицы","8 минут","Поставьте ноги на ширине плеч. Отводите таз назад, держите спину ровно и направляйте колени по линии носков."),
    WorkoutItem("Отжимания","Грудь, плечи и руки","6 минут","Сохраняйте прямую линию тела. Опускайтесь плавно и не прогибайте поясницу."),
    WorkoutItem("Выпады","Баланс и мышцы ног","7 минут","Сделайте шаг вперёд и опуститесь до комфортного угла в коленях. Чередуйте ноги.")
)
private val tips = listOf(
    Tip("Управление расписанием","Начните с трёх тренировок в неделю. Чередуйте силовые упражнения и дни восстановления."),
    Tip("Планы тренировок","Сочетайте упражнения на разные группы мышц. Оставляйте время на отдых и выбирайте подходящую нагрузку."),
    Tip("Контроль прогресса","Записывайте длительность тренировок и количество повторений. Сравнивайте результаты раз в неделю."),
    Tip("Задать вопрос тренеру","Если техника вызывает сомнения, остановитесь и уточните правильное выполнение. Не тренируйтесь через боль.")
)
private val designs = listOf(
    Design("Заставка FITGO",R.drawable.screen_splash,"Исходный экран запуска приложения"),
    Design("Вход",R.drawable.screen_login,"Исходный макет авторизации"),
    Design("Регистрация",R.drawable.screen_register,"Исходный макет создания аккаунта"),
    Design("Главное меню",R.drawable.screen_menu,"Главный экран с навигацией"),
    Design("Упражнения",R.drawable.screen_exercises,"Экран выбора и выполнения упражнения"),
    Design("Статистика",R.drawable.screen_statistics,"Экран показателей активности"),
    Design("Помощь тренера",R.drawable.screen_trainer,"Советы и управление тренировками"),
    Design("Тренировка началась",R.drawable.screen_training_started,"Экран подтверждения запуска"),
    Design("Подключение",R.drawable.screen_connection,"Экран подключения устройства")
)

@Composable private fun FitGoApp() {
    var tab by remember { mutableStateOf(Tab.HOME) }
    var dark by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf<WorkoutItem?>(null) }
    var design by remember { mutableStateOf<Design?>(null) }
    var showGallery by remember { mutableStateOf(false) }
    val light=lightColorScheme(primary=Blue,secondary=Color(0xFF20B88A),background=Color(0xFFF5F7FC),surface=Color.White)
    val night=darkColorScheme(primary=Color(0xFF91ADFF),secondary=Color(0xFF55D6B0))
    MaterialTheme(colorScheme=if(dark) night else light) {
        Surface(Modifier.fillMaxSize(),color=MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(14.dp),
                    verticalAlignment=Alignment.CenterVertically) {
                    Image(painterResource(R.mipmap.logo_fg),"Логотип FITGO",
                        Modifier.size(42.dp).clip(CircleShape).clickable { showGallery=true },contentScale=ContentScale.Fit)
                    Column(Modifier.weight(1f).padding(start=10.dp)) {
                        Text("FITGO",fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.primary,fontSize=19.sp)
                        Text("Тренируйся. Развивайся.",style=MaterialTheme.typography.labelSmall)
                    }
                    Text(if(dark) "☀" else "☾",Modifier.clickable { dark=!dark }.padding(10.dp),fontSize=22.sp)
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        showGallery -> DesignGallery(onBack={ showGallery=false }, onChoose={ design=it; showGallery=false })
                        design!=null -> DesignPreview(design!!) { design=null }
                        chosen!=null -> ExerciseDetails(chosen!!) { chosen=null }
                        else -> when(tab) {
                            Tab.HOME -> Home({tab=Tab.EXERCISES},{tab=Tab.STATS},{design=designs[3]})
                            Tab.EXERCISES -> ExerciseList { chosen=it }
                            Tab.STATS -> Statistics()
                            Tab.TRAINER -> Trainer()
                        }
                    }
                }
                if(design==null && chosen==null && !showGallery) NavigationBar {
                    Tab.values().forEach { t -> NavigationBarItem(selected=tab==t,onClick={tab=t},
                        icon={Text(t.icon,fontSize=20.sp)},label={Text(t.title,maxLines=1)}) }
                }
            }
        }
    }
}

@Composable private fun DesignImage(item:Design, modifier:Modifier=Modifier, onClick:()->Unit={}) {
    Card(modifier.clickable(onClick=onClick),shape=RoundedCornerShape(18.dp)) {
        Image(painterResource(item.image),item.title,Modifier.fillMaxWidth().height(160.dp),contentScale=ContentScale.Crop)
        Column(Modifier.padding(12.dp)) {
            Text(item.title,fontWeight=FontWeight.Bold)
            Text(item.desc,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable private fun Home(onExercises:()->Unit,onStats:()->Unit,onDesign:()->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("Добро пожаловать!",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        Text("Твоя тренировка начинается сегодня",color=MaterialTheme.colorScheme.onSurfaceVariant)
        Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primary)) {
            Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("Цель на сегодня",color=Color.White.copy(alpha=.85f))
                Text("30 минут активности",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold)
                LinearProgressIndicator(progress={.6f},modifier=Modifier.fillMaxWidth(),color=Color.White,
                    trackColor=Color.White.copy(alpha=.25f))
                Text("18 из 30 минут выполнено",color=Color.White)
            }
        }
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Quick("Упражнения","Выбрать тренировку",Modifier.weight(1f),onExercises)
            Quick("Статистика","Посмотреть прогресс",Modifier.weight(1f),onStats)
        }
        Text("Твой FITGO",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
        DesignImage(designs[3],Modifier.fillMaxWidth(),onDesign)
        Text("Оригинальные изображения экранов сохранены в проекте.",
            style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable private fun Quick(title:String,sub:String,modifier:Modifier,click:()->Unit) {
    Card(modifier.clickable(onClick=click),shape=RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Text(title,color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold)
            Text(sub,style=MaterialTheme.typography.bodySmall)
            Text("Открыть →",color=MaterialTheme.colorScheme.primary)
        }
    }
}
@Composable private fun ExerciseList(onPick:(WorkoutItem)->Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Упражнения",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        DesignImage(designs[4],Modifier.fillMaxWidth()) { onPick(exercises[0]) }
        Text("Все упражнения",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,
            modifier=Modifier.padding(vertical=10.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp)) {
            items(exercises) { e ->
                Card(Modifier.fillMaxWidth().clickable { onPick(e) },shape=RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(13.dp),verticalAlignment=Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(13.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha=.12f)),contentAlignment=Alignment.Center) {
                            Text("🏃",fontSize=23.sp)
                        }
                        Column(Modifier.weight(1f).padding(start=12.dp)) {
                            Text(e.name,fontWeight=FontWeight.Bold)
                            Text(e.info,style=MaterialTheme.typography.bodySmall)
                            Text(e.time,color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.labelMedium)
                        }
                        Text("›",fontSize=25.sp,color=MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}
@Composable private fun ExerciseDetails(e:WorkoutItem,back:()->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Text("← Назад",Modifier.clickable(onClick=back),color=MaterialTheme.colorScheme.primary)
        DesignImage(designs[4],Modifier.fillMaxWidth())
        Text(e.name,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        Text("${e.info} • ${e.time}")
        Card { Column(Modifier.padding(16.dp)) {
            Text("Техника выполнения",fontWeight=FontWeight.Bold,style=MaterialTheme.typography.titleLarge)
            Text(e.details,modifier=Modifier.padding(top=8.dp),lineHeight=22.sp)
        } }
        var started by remember(e) { mutableStateOf(false) }
        Button(onClick={started=!started},modifier=Modifier.fillMaxWidth()) {
            Text(if(started) "Тренировка началась ✓" else "Начать тренировку")
        }
    }
}
@Composable private fun Statistics() {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("Статистика",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        DesignImage(designs[5],Modifier.fillMaxWidth())
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Stat("Вес","72 кг","−1,2 кг",Modifier.weight(1f)); Stat("Калории","1 840","+8%",Modifier.weight(1f))
        }
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Stat("Регулярность","86%","+12%",Modifier.weight(1f)); Stat("Тренировки","12","за месяц",Modifier.weight(1f))
        }
    }
}
@Composable private fun Stat(title:String,value:String,change:String,modifier:Modifier) {
    Card(modifier,shape=RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Text(title,style=MaterialTheme.typography.bodySmall)
            Text(value,style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
            Text(change,color=MaterialTheme.colorScheme.secondary,style=MaterialTheme.typography.labelMedium)
        }
    }
}
@Composable private fun Trainer() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Помощь тренера",style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        DesignImage(designs[6],Modifier.fillMaxWidth())
        Text("Советы FITGO",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold,
            modifier=Modifier.padding(vertical=9.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) { items(tips) { AnimatedTip(it) } }
    }
}
@Composable private fun AnimatedTip(t:Tip) {
    var expanded by remember { mutableStateOf(false) }
    val color by animateColorAsState(if(expanded) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,label="tipBackground")
    Card(Modifier.fillMaxWidth().animateContentSize().clickable { expanded=!expanded },
        shape=RoundedCornerShape(16.dp),colors=CardDefaults.cardColors(containerColor=color)) {
        Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(t.title,Modifier.weight(1f),fontWeight=FontWeight.Bold)
                Text(if(expanded) "−" else "+",fontSize=22.sp,color=MaterialTheme.colorScheme.primary)
            }
            if(expanded) Text(t.body,lineHeight=22.sp)
            else Text("Нажми, чтобы открыть совет",style=MaterialTheme.typography.bodySmall)
        }
    }
}
@Composable private fun DesignPreview(item:Design,back:()->Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(15.dp),
        verticalArrangement=Arrangement.spacedBy(12.dp)) {
        Text("← Назад",Modifier.clickable(onClick=back),color=MaterialTheme.colorScheme.primary)
        Text(item.title,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Bold)
        Image(painterResource(item.image),item.title,Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)),
            contentScale=ContentScale.FillWidth)
        Text(item.desc,color=MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Оригинальное изображение из исходного проекта FITGO",
            style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary)
    }
}

@Composable private fun DesignGallery(onBack:()->Unit,onChoose:(Design)->Unit) {
    Column(Modifier.fillMaxSize().padding(15.dp)) {
        Text("← Назад",Modifier.clickable(onClick=onBack),color=MaterialTheme.colorScheme.primary)
        Text("Экраны дизайна FITGO",style=MaterialTheme.typography.headlineMedium,
            fontWeight=FontWeight.Bold,modifier=Modifier.padding(vertical=10.dp))
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)) {
            items(designs) { item -> DesignImage(item,Modifier.fillMaxWidth()) { onChoose(item) } }
        }
    }
}
