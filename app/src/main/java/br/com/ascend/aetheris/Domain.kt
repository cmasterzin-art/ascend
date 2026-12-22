package br.com.ascend.aetheris

import androidx.room.*
import java.time.*
import kotlin.math.*

val attributes = listOf("Intelecto", "Vigor", "Disciplina", "Equilíbrio", "Criatividade")
val classes = listOf("Guerreiro", "Mago", "Guardião", "Explorador", "Artífice")
val classDescriptions = listOf("Ferro, vigília e resistência. Guarda a passagem quando o vento apaga os rastros.", "Lê as runas deixadas nas pedras. Nem todo conhecimento deseja ser despertado.", "Sustenta juramentos antigos, entre o musgo e a muralha. Sabe o valor de um abrigo.", "Conhece o peso do céu e a direção dos rios. Seus mapas guardam também as ausências.", "Trabalha madeira, cobre e memória. Reconhece uma ferramenta pelas marcas de quem a usou.")
val glyphs = listOf("✦", "◆", "☽", "❖", "✧", "⚑", "◈", "✺")
val palette = listOf(0xFFD9AD61, 0xFF7299F4, 0xFFA084E8, 0xFF67BE92, 0xFFE39483)
val weekdays = listOf("S", "T", "Q", "Q", "S", "S", "D")
fun today(clock: Clock = Clock.systemDefaultZone()): String = LocalDate.now(clock).toString()
fun weekOf(date: String): String = LocalDate.parse(date).with(java.time.DayOfWeek.MONDAY).toString()
fun uid(): String = java.util.UUID.randomUUID().toString()

@Entity(tableName="player")
data class Player(@PrimaryKey val id: Int = 1, val name: String = "", val heroClass: Int = 1, val color: Int = 1, val face: Int = 0, val outfit: Int = 0, val frame: Int = 0, val title: String = "O Desperto", val goals: String = "", val created: String = today(), @ColumnInfo(defaultValue="''") val specialization: String = "")
@Entity(tableName="habits")
data class Habit(@PrimaryKey val id: String = uid(), val name: String = "", val description: String = "", val icon: Int = 0, val color: Int = 1, val category: String = "Estudo", val attribute: Int = 0, val difficulty: Int = 1, val type: Int = 0, val target: Int = 1, val unit: String = "vez", val days: String = "1,2,3,4,5,6,7", val time: String = "08:00", val xp: Int = 50, val coins: Int = 5, val points: Int = 5, val proportional: Boolean = false, val reminder: Boolean = false, val paused: Boolean = false, val archived: Boolean = false, val deleted: Boolean = false, val position: Int = 0, val created: String = today(), val scheduleHistory: String = "", @ColumnInfo(defaultValue="''") val templateId:String="", @ColumnInfo(defaultValue="''") val narrativeName:String="", @ColumnInfo(defaultValue="1") val trackStreak:Boolean=true, @ColumnInfo(defaultValue="''") val areaId:String="")
@Entity(tableName="records", foreignKeys=[ForeignKey(entity=Habit::class,parentColumns=["id"], childColumns=["habitId"], onDelete=ForeignKey.RESTRICT)], indices=[Index("habitId")])
data class HabitRecord(@PrimaryKey val id: String, val habitId: String, val date: String, val progress: Int, val target: Int, val xp: Int, val coins: Int, val points: Int, val attribute: Int, val proportional: Boolean, val type: Int, val category: String, val unit: String, val name: String, val scheduled: Boolean = true) { val complete get() = progress >= target }
@Entity(tableName="ledger")
data class Reward(@PrimaryKey val id: String, val xp: Long = 0, val coins: Long = 0, val points: Long = 0, val attribute: Int = -1, val date: String = today(), val label: String = "")
@Entity(tableName="quests")
data class Quest(@PrimaryKey val id: String = uid(), val name: String, val description: String = "", val period: Int = 2, val metric: Int = 0, val target: Int = 3, val habitIds: String = "", val xp: Int = 50, val coins: Int = 10, val deadline: String = "", val special: String = "", val attribute: Int = -1, @ColumnInfo(defaultValue="''") val sagaStart:String="", @ColumnInfo(defaultValue="''") val sagaBaseline:String="", @ColumnInfo(defaultValue="0") val sagaState:Int=0, @ColumnInfo(defaultValue="''") val sagaEnd:String="", @ColumnInfo(defaultValue="0") val sagaStopped:Long=0, @ColumnInfo(defaultValue="0") val focusRuleVersion:Int=0)
@Entity(tableName="claims")
data class Claim(@PrimaryKey val id: String, val questId: String, val occurrence: String, val date: String = today(), val xp:Int=0, val coins:Int=0, val target:Int=1, val metric:Int=0, val habitIds:String="", val period:Int=2, val attribute:Int = -1, val deadline:String="", @ColumnInfo(defaultValue="''") val sagaStart:String="", @ColumnInfo(defaultValue="''") val sagaBaseline:String="", @ColumnInfo(defaultValue="0") val focusRuleVersion:Int=0)
@Entity(tableName="assets")
data class Asset(@PrimaryKey val id: String, val kind: String, val stage: Int = 1, val equipped: Boolean = false, val date: String = today(), @ColumnInfo(defaultValue="''") val memorySpeaker:String="", @ColumnInfo(defaultValue="''") val memoryText:String="")
@Entity(tableName="achievements")
data class Unlocked(@PrimaryKey val id: String, val date: String = today())
@Entity(tableName="diary")
data class Journal(@PrimaryKey val id: String = uid(), val title: String = "", val text: String = "", val date: String = today())
@Entity(tableName="routines")
data class Routine(@PrimaryKey val id: String = uid(), val name: String, val habitIds: String, val time: String = "08:00")
@Entity(tableName="rest_days")
data class RestDay(@PrimaryKey val date: String)
@Entity(tableName="focus", indices=[Index("habitId"), Index("pathId"), Index("taskId")])
data class Focus(
    @PrimaryKey val id: Int = 1,
    val habitId: String = "",
    val date: String = today(),
    val duration: Int = 25,
    val elapsed: Long = 0,
    val startedAt: Long = 0,
    val baseline: Int = 0,
    @ColumnInfo(defaultValue="''") val sessionId:String="",
    @ColumnInfo(defaultValue="0") val beganAt:Long=0,
    @ColumnInfo(defaultValue="''") val pathId:String="",
    @ColumnInfo(defaultValue="''") val taskId:String="",
    @ColumnInfo(defaultValue="''") val targetLabel:String="",
    @ColumnInfo(defaultValue="''") val blockId:String="",
    @ColumnInfo(defaultValue="'free'") val mode:String="free",
    @ColumnInfo(defaultValue="'work'") val phase:String="work",
    @ColumnInfo(defaultValue="25") val workMinutes:Int=25,
    @ColumnInfo(defaultValue="5") val shortBreakMinutes:Int=5,
    @ColumnInfo(defaultValue="15") val longBreakMinutes:Int=15,
    @ColumnInfo(defaultValue="4") val totalCycles:Int=4,
    @ColumnInfo(defaultValue="1") val currentCycle:Int=1,
    @ColumnInfo(defaultValue="0") val autoAdvance:Boolean=false,
    @ColumnInfo(defaultValue="0") val startedRealtimeMs:Long=0L,
    @ColumnInfo(defaultValue="0") val pauseCount:Int=0,
    @ColumnInfo(defaultValue="''") val intervalsJson:String="",
    @ColumnInfo(defaultValue="0") val clockAnomaly:Boolean=false
) {
    val isBreakPhase get() = phase == "short_break" || phase == "long_break"
    fun activePhaseMinutes(): Int = when (phase) {
        "short_break" -> shortBreakMinutes.coerceAtLeast(1)
        "long_break" -> longBreakMinutes.coerceAtLeast(1)
        else -> duration.coerceAtLeast(1)
    }
    fun seconds(now: Long = System.currentTimeMillis(), nowRealtimeMs: Long = 0L): Long {
        val monoDelta = if (startedRealtimeMs > 0L && nowRealtimeMs > 0L && nowRealtimeMs >= startedRealtimeMs) {
            (nowRealtimeMs - startedRealtimeMs) / 1000L
        } else 0L
        val delta = when {
            startedAt <= 0L -> 0L
            monoDelta > 0L -> monoDelta
            else -> max(0L, (now - startedAt) / 1000L)
        }
        return (elapsed + delta).coerceAtMost(activePhaseMinutes() * 60L)
    }
    fun isPhaseCompleted(now: Long = System.currentTimeMillis(), nowRealtimeMs: Long = 0L): Boolean =
        seconds(now, nowRealtimeMs) >= activePhaseMinutes() * 60L
    fun hasClockAnomaly(now: Long = System.currentTimeMillis(), nowRealtimeMs: Long = 0L): Boolean {
        if (clockAnomaly) return true
        if (startedAt <= 0L) return false
        if (now < startedAt - 5_000L) return true
        if (startedRealtimeMs > 0L && nowRealtimeMs > 0L && nowRealtimeMs >= startedRealtimeMs) {
            val monoSec = (nowRealtimeMs - startedRealtimeMs) / 1000L
            val wallSec = (now - startedAt) / 1000L
            if (kotlin.math.abs(wallSec - monoSec) > 120L) return true
        }
        return false
    }
}

data class GameState(val player: Player? = null, val habits: List<Habit> = emptyList(), val records: List<HabitRecord> = emptyList(), val ledger: List<Reward> = emptyList(), val quests: List<Quest> = emptyList(), val claims: List<Claim> = emptyList(), val assets: List<Asset> = emptyList(), val achievements: List<Unlocked> = emptyList(), val journal: List<Journal> = emptyList(), val routines: List<Routine> = emptyList(), val focus: Focus? = null, val restDays: List<RestDay> = emptyList(), val plans:List<PlanException> = emptyList(), val focusSessions:List<FocusSession> = emptyList(), val paths:List<PersonalPath> = emptyList(), val pathStages:List<PathStage> = emptyList(), val pathTasks:List<PathTask> = emptyList(), val pathSubtasks:List<PathSubtask> = emptyList(), val pathHabitLinks:List<PathHabitLink> = emptyList(), val timeBlocks:List<TimeBlock> = emptyList(), val agendaEvents:List<AgendaEvent> = emptyList(), val inboxItems:List<InboxItem> = emptyList(), val notebooks:List<KnowledgeNotebook> = emptyList(), val knowledgePages:List<KnowledgePage> = emptyList(), val knowledgeLinks:List<KnowledgePageLink> = emptyList(), val knowledgeReferences:List<KnowledgeReference> = emptyList(), val flashcards:List<Flashcard> = emptyList(), val flashcardReviews:List<FlashcardReview> = emptyList(), val loadouts:List<EquipmentLoadout> = emptyList(), val heraldry:HeraldryProfile? = null, val availabilityWindows:List<AvailabilityWindow> = emptyList(), val availabilityExceptions:List<AvailabilityException> = emptyList(), val planningConfig:PlanningConfig? = null, val taskDependencies:List<TaskDependency> = emptyList(), val pathMilestones:List<PathMilestone> = emptyList(), val lifeAreas:List<LifeArea> = emptyList(), val strategicGoals:List<StrategicGoal> = emptyList(), val appliedPlans:List<AppliedPlanRecord> = emptyList(), val recurrenceRules:List<RecurrenceRule> = emptyList()) {
    val xp get() = ledger.sumOf{it.xp}.coerceAtLeast(0)
    val level get() = Progression.level(xp)
    val rawCoins get() = ledger.sumOf{it.coins}
    val coins get() = rawCoins.coerceAtLeast(0)
    val debt get() = (-rawCoins).coerceAtLeast(0)
    val xpDebt get() = (-ledger.sumOf{it.xp}).coerceAtLeast(0)
    fun points(attr: Int) = ledger.filter{it.attribute==attr}.sumOf{it.points}.coerceAtLeast(0)
    fun record(habitId: String, date: String = today()) = records.find{it.habitId==habitId && it.date==date}
    @delegate:Transient val restDates by lazy { restDays.map{it.date}.toSet() }
    @delegate:Transient val planIndex by lazy { plans.associateBy{it.id} }
    fun planned(h:Habit,date:String)=scheduled(h,date,restDates,plans,planIndex)
    fun due(date: String = today()) = habits.filter{planned(it,date)}.sortedBy{it.position}
}
object Progression {
    fun threshold(level: Int): Long = 25L*(level-1)*(level+2)
    fun requirement(level: Int): Long = 100L + 50L*(level-1)
    fun level(xp: Long): Int { val root = ((sqrt(9.0+4.0*(xp.coerceAtLeast(0)/25.0))-1)/2).toInt().coerceAtLeast(1); var n=root; while(threshold(n+1)<=xp) n++; while(threshold(n)>xp && n>1) n--; return n }
    fun current(xp: Long) = xp-threshold(level(xp))
    fun reward(max: Int, progress: Int, target: Int, proportional: Boolean): Long = if(proportional) max.toLong()*progress.coerceIn(0,target)/target.coerceAtLeast(1) else if(progress>=target) max.toLong() else 0L
}
fun scheduled(h: Habit, date: String, restDates: Set<String> = emptySet(), plans:List<PlanException> = emptyList(), index:Map<String,PlanException>?=null): Boolean {
    if(date<h.created || date in restDates) return false
    val entry=h.scheduleHistory.split(';').map{it.split('|')}.filter{it.size==3 && it[0]<=date}.maxByOrNull{it[0]}
    val days=entry?.get(1)?:h.days
    val paused=entry?.get(2)?.toBooleanStrictOrNull()?:(h.paused||h.archived||h.deleted)
    if(paused || date>=today()&&(h.paused||h.archived||h.deleted))return false
    return (if(index==null)plans.find{it.habitId==h.id&&it.date==date} else index["${h.id}@$date"])?.include ?: (LocalDate.parse(date).dayOfWeek.value.toString() in days.split(','))
}
fun streak(h: Habit, records: List<HabitRecord>, end: String=today(), restDates: Set<String> = emptySet(), plans:List<PlanException> = emptyList()): Int {
    if(!h.trackStreak) return 0
    val dates=records.filter{it.habitId==h.id && it.complete}.map{it.date}.toSet()
    var day=LocalDate.parse(end); var count=0; var skippedToday=false
    repeat(36600) {
        if(day.toString()<h.created) return count
        if(scheduled(h,day.toString(),restDates,plans)) {
            if(day.toString() in dates) count++ else if(day.toString()==end && !skippedToday) skippedToday=true else return count
        }
        day=day.minusDays(1)
    }; return count
}
fun occurrence(q: Quest,date: String=today()) = when(q.period){0->date; 1,3->weekOf(date); else->"once"}
fun questProgress(q: Quest,s: GameState, occ: String = occurrence(q)): Long {
    if(q.sagaStart.isNotBlank()) return sagaProgress(q,s)
    val selected=q.habitIds.split(',').filter{it.isNotBlank()}.toSet()
    val rs=s.records.filter{r -> (selected.isEmpty() || r.habitId in selected) && (q.attribute<0 || r.attribute==q.attribute) && when(q.period){0->r.date==occ;1,3->r.date>=occ && r.date<=LocalDate.parse(occ).plusDays(6).toString();else->true} && (q.deadline.isEmpty() || r.date<=q.deadline)}
    return when(q.metric){1->rs.filter{it.type==2}.sumOf{it.progress.toLong()};2->rs.sumOf{Progression.reward(it.xp,it.progress,it.target,it.proportional)};3->rs.filter{it.unit.contains("página",true)}.sumOf{it.progress.toLong()};else->rs.count{it.complete}.toLong()}
}
data class AchievementDef(val id: String, val name: String, val description: String, val rarity: String, val icon: String, val target: Long, val coins: Long = 5)
val achievementDefs=listOf(
    AchievementDef("forest","Testemunha da Floresta","Resgatar a Vigília da Floresta.","Épica","◈",1),
    AchievementDef("first","O Primeiro Passo","Concluir um hábito.","Comum","✦",1),
    AchievementDef("five","Despertar","Alcançar o nível 5.","Rara","❖",5),
    AchievementDef("study","Mente Incansável","Acumular 20 horas de foco registrado em Intelecto.","Épica","◈",1200),
    AchievementDef("hundred","Guardião da Rotina","Concluir 100 hábitos.","Épica","◆",100),
    AchievementDef("streak","A Chama Persistente","Manter uma sequência de 7 dias programados.","Rara","✺",7),
    AchievementDef("return","O Retorno do Herói","Concluir um hábito após 7 dias sem registros completos.","Rara","☽",1),
    AchievementDef("fifty","Lenda de Aetheris","Alcançar o nível 50.","Lendária","⚑",50),
    AchievementDef("restore","Pedras que Recordam","Restaurar uma construção da vila.","Rara","◇",1),
    AchievementDef("mimir_first_tome","Primeiro Tomo","Criar seu primeiro caderno na Biblioteca de Mímir.","Comum","▤",1,coins=0),
    AchievementDef("mimir_first_rune","A Primeira Runa","Concluir sua primeira revisão nas Runas da Memória.","Comum","◈",1,coins=0),
    AchievementDef("mimir_ten_cards","Memória de Mímir","Revisar 10 flashcards distintos nas Runas da Memória.","Rara","❖",10,coins=0),
    AchievementDef("mimir_five_days","Guardião do Conhecimento","Revisar flashcards em 5 dias distintos.","Rara","☽",5,coins=0),
    AchievementDef("mimir_sage","Sábio dos Reinos","Reunir 10 páginas e 3 ligações entre notas na Biblioteca de Mímir.","Épica","✦",1,coins=0),
    AchievementDef("library_portico","Abertura das Eras","Concluir O Primeiro Manuscrito na Biblioteca das Eras.","Rara","▤",1,coins=5),
    AchievementDef("library_ages","Guardião das Eras","Restaurar a Biblioteca das Eras concluindo O Juramento da Sabedoria.","Épica","◈",1,coins=10),
    AchievementDef("mountains_trail","Passo de Ferro","Concluir O Caminho dos Antigos nas Montanhas da Disciplina.","Rara","◆",1,coins=5),
    AchievementDef("mountains_discipline","Testemunha dos Cumes","Restaurar as Montanhas da Disciplina concluindo O Silêncio dos Cumes.","Épica","❖",1,coins=10))
fun achievementProgress(a: AchievementDef,s: GameState): Long = when(a.id){
    "forest"->if(expeditionComplete(s,forestExpeditions.last()))1 else 0
    "library_portico"->if(expeditionComplete(s,libraryExpeditions.first()))1 else 0
    "library_ages"->if(expeditionComplete(s,libraryExpeditions.last()))1 else 0
    "mountains_trail"->if(expeditionComplete(s,mountainsExpeditions.first()))1 else 0
    "mountains_discipline"->if(expeditionComplete(s,mountainsExpeditions.last()))1 else 0
    "first","hundred"->s.records.count{it.complete}.toLong()
    "five","fifty"->s.level.toLong()
    "study"->s.records.filter{it.type==2 && it.attribute==0}.sumOf{it.progress.toLong()}
    "streak"->s.habits.maxOfOrNull{streak(it,s.records,restDates=s.restDates,plans=s.plans)}?.toLong()?:0
    "return"->{val ds=s.records.filter{it.complete}.map{LocalDate.parse(it.date)}.distinct().sorted(); if(ds.zipWithNext().any{(x,y)->java.time.temporal.ChronoUnit.DAYS.between(x,y)>=7}) 1 else 0}
    "restore"->s.assets.count{it.kind=="building"}.toLong()
    "mimir_first_tome"->if(s.notebooks.isNotEmpty()) 1 else 0
    "mimir_first_rune"->if(s.flashcardReviews.isNotEmpty()) 1 else 0
    "mimir_ten_cards"->s.flashcardReviews.map{it.flashcardId}.distinct().size.toLong()
    "mimir_five_days"->s.flashcardReviews.map{it.reviewDate}.distinct().size.toLong()
    "mimir_sage"->if(s.knowledgePages.count{!it.archived}>=10 && s.knowledgeLinks.size>=3) 1 else 0
    else->0
}
data class ShopItem(val id:String,val name:String,val kind:String,val cost:Int,val description:String,val symbol:String)
val shopItems=listOf(
    ShopItem("scholar-bg","Biblioteca Interior","background",0,"Estantes e luz arcana no fundo do retrato.","▤"),
    ShopItem("rune-frame","Círculo das Runas","frame",0,"Uma moldura de runas para quem retorna aos livros.","◈"),
    ShopItem("ember-amulet","Brasa Persistente","accessory",0,"Um cristal de âmbar junto ao coração.","◈"),
    ShopItem("will-helm","Coroa da Vontade","head",0,"Três pontas de ouro honram seus retornos.","♜"),
    ShopItem("craft-blade","Lâmina do Artífice","weapon",0,"Espada cerimonial de luz azul. Inteiramente cosmética.","◆"),
    ShopItem("dawn-outfit","Vestes da Aurora","outfit",0,"Um manto verde com acabamentos solares.","✧"),
    ShopItem("traveler-helm","Elmo do Viajante","head",40,"Um elmo de cobre para os caminhos de Aetheris.","♜"),
    ShopItem("silver-blade","Lâmina do Regresso","weapon",55,"Uma lâmina prateada, sem bônus de combate.","◆"),
    ShopItem("aether-amulet","Gota de Aether","accessory",35,"Um cristal azul preso ao manto.","◈"),
    ShopItem("cloak","Manto das Eras","outfit",60,"Um manto violeta tecido com histórias recuperadas.","✧"),
    ShopItem("armor","Armadura da Aurora","outfit",100,"O cobre da aurora acompanha cada novo começo.","◆"),
    ShopItem("frame","Círculo Astral","frame",45,"Uma moldura marcada pelas constelações de Aetheris.","◈"),
    ShopItem("night","Céu de Aetheris","background",70,"Um céu de estrelas para o retrato do aventureiro.","☽"),
    ShopItem("lyra","Lyra · Raposa Espiritual","companion",80,"Conhece o cheiro dos livros que ainda não foram escritos.","♧"),
    ShopItem("corvus","Corvus · Corvo Arcano","companion",100,"Observa os caminhos que a névoa tenta esconder.","✦"),
    ShopItem("ignis","Ignis · Dragão Jovem","companion",150,"Guarda uma brasa para os dias frios.","✺"),
    ShopItem("mist-clasp","Broche da Vigília","accessory",0,"Ferro, bronze e uma pedra azul. O fecho recebido ao atravessar as três provações do Guardião da Névoa.","◈"),
    ShopItem("eternal-memory-medallion","Medalhão da Memória Eterna","accessory",0,"Bronze entalhado e vidro boreal. Relíquia concedida ao selar O Juramento da Sabedoria na Biblioteca das Eras.","◈"),
    ShopItem("firmament-compass","Bússola do Firmamento","accessory",0,"Aro de ferro forjado com agulha boreal. Relíquia recebida ao concluir O Silêncio dos Cumes nas Montanhas da Disciplina.","❖"),
    ShopItem("scribes-ring","Anel dos Escribas","accessory",0,"Prata oxidada com entrelace nórdico. Relíquia recuperada no Acervo Submerso da Biblioteca das Eras.","◇"),
    ShopItem("boreal-vigil-brooch","Broche da Vigília Boreal","accessory",0,"Fíbula nórdica de bronze e pedra gélida. Relíquia obtida ao reacender a Torre da Vigília nas Montanhas da Disciplina.","✦"),
    ShopItem("lantern","Lanterna do Regresso","decoration",30,"Uma luz na praça, à espera dos viajantes.","◇"),
    // 1.7.3 — A Forja de Darian (fabricação exclusiva na Forja; nunca compráveis na Loja)
    ShopItem("oath-helm","Elmo do Juramento","head",0,"Elmo nórdico aberto em ferro martelado e bronze, forjado por Darian para quem sustenta a própria palavra.","♜"),
    ShopItem("mimir-runic-crown","Coroa Rúnica de Mímir","head",0,"Diadema de bronze antigo, prata oxidada e pedra-da-lua entalhado com runas da memória.","◈"),
    ShopItem("north-mail","Cota do Norte","outfit",0,"Cota de malha escura com manto de lã vulcânica e ombreiras de ferro rebitado.","◆"),
    ShopItem("scribe-robes","Vestes do Escriba","outfit",0,"Vestes nórdicas de linho em ardósia com acabamento em bronze antigo para longos estudos.","▤"),
    ShopItem("rune-mantle","Manto das Runas","outfit",0,"Manto pesado de obsidiana com alças de couro e borda geométrica entalhada na Forja.","✧"),
    ShopItem("vigil-armor","Armadura da Vigília","outfit",0,"Armadura lamelar de ferro negro e couro fervido forjada para a disciplina dos cumes.","◆"),
    ShopItem("yggdrasil-brooch","Fíbula de Yggdrasil","accessory",0,"Broche circular de bronze antigo gravado com a árvore dos reinos para prender o manto.","❖"),
    ShopItem("nine-realms-frame","Moldura dos Nove Reinos","frame",0,"Moldura lendária de ferro negro, bronze antigo e prata coroada pelo brasão de Yggdrasil.","✦"),
    // 1.7.3.1 — O Legado das Runas (4 novas peças da Forja de Darian)
    ShopItem("vigil-axe","Machado da Vigília","weapon",0,"Machado barbado cosmético em ferro escurecido e freixo entalhado. Sem bônus de combate.","◆"),
    ShopItem("runic-staff","Cajado Rúnico","weapon",0,"Bordão cosmético de madeira ancestral, bronze e pedra rúnica inspirado na Biblioteca das Eras.","◈"),
    ShopItem("northern-blade","Lâmina do Norte","weapon",0,"Espada cerimonial em aço forjado e prata oxidada com pomo nórdico. Inteiramente cosmética.","✦"),
    ShopItem("constellation-brooch","Broche das Constelações","accessory",0,"Fíbula de prata oxidada, bronze antigo e pedra azul boreal presa ao manto do aventureiro.","❖"))
val buildings=listOf("A Biblioteca","A Forja","O Jardim","A Torre do Cronista","A Praça Central")
val regions=listOf("Vila do Despertar","Floresta da Persistência","Biblioteca das Eras","Montanhas da Disciplina","Santuário do Equilíbrio","Fortaleza da Vontade")
val regionLevels=listOf(1,3,5,8,12,20)
val regionDescriptions=listOf("As pedras ainda guardam o calor de uma comunidade. A primeira chama aguarda suas mãos.","Sob a névoa, raízes continuam abrindo caminhos. Aqui, cada retorno deixa uma trilha.","Estantes vazias guardam as marcas de livros que um dia voltarão. O conhecimento reconstrói suas paredes.","Os cumes não pedem pressa. Somente o passo seguinte.","Entre fontes silenciosas, o mundo reaprende a respirar.","A última muralha não foi erguida contra invasores, mas contra o esquecimento.")
val chapterNames=listOf("I · O Despertar","II · Ecos da Estagnação","III · A Primeira Chama","IV · O Caminho Esquecido","V · A Biblioteca das Eras","VI · As Promessas do Bosque","VII · A Cartógrafa do Silêncio","VIII · A Fortaleza da Vontade","IX · A Aurora de Aetheris")
val chapterTexts get()=initialChapterTexts+laterChapterTexts
private val initialChapterTexts get()=listOf(
    "Você desperta ao som de um sino que não se move. Na praça, uma figura recolhe nomes apagados de uma placa de pedra.\n\n— Ainda não sei o seu — diz o Cronista. — Mas talvez você possa me ajudar a lembrar os outros.\n\nA vila tem portas sem moradores e uma fonte sem água. Em sua palma, uma brasa pequena ilumina uma única palavra: começar.\n\n— As armas ficaram na casa do ferreiro — ele acrescenta. — Antes delas, precisamos descobrir se a porta ainda abre.",
    "Ao voltar de sua primeira tarefa, você encontra uma janela acesa. Não havia ninguém ali antes.\n\nO Cronista toca a moldura. A madeira deixou de apodrecer.\n\n— Chamamos de Estagnação aquilo que cresce quando ninguém retorna. Ela não vence batalhas. Apenas espera.\n\nVocê pergunta se uma única janela pode mudar alguma coisa. Ele abre o caderno. Na página, surge o desenho de uma casa inteira.\n\n— A janela é fato. O resto ainda é hipótese.",
    "Quando a primeira construção recebe pedras novas, o sino finalmente se move. O som não é alto. Ainda assim, pássaros levantam voo além da névoa.\n\nO Cronista deixa o caderno no chão e ajuda a varrer a entrada. Pela primeira vez, parece menos uma sombra.\n\n— Pensei que estivesse registrando uma ruína — admite. — Talvez estivesse esperando uma história nova.\n\nNa praça, a Chama da Ascensão encontra abrigo. Aetheris não está pronta. Mas agora tem um lugar para receber quem voltar.",
    "Uma trilha aparece além dos portões. No chão, marcas antigas de rodas seguem até a floresta. O Cronista entrega um mapa incompleto.\n\n— Não desenhei o que ainda não atravessamos.\n\nEntre as árvores, pequenas lanternas apagadas indicam uma estrada. Você acende a primeira. A seguinte balança sobre um vau. Será preciso esperar a água baixar.",
    "A porta da Biblioteca das Eras se abre sem ruído. Há pó sobre as mesas, mas nenhum sobre os livros.\n\nEm cada lombada, um assunto que alguém abandonou antes de entender. Elyra retira uma tira de tecido de entre duas páginas. O Cronista espera que ela termine antes de escolher um volume.\n\n— Algumas cidades são reconstruídas com pedra. Esta precisa de perguntas.\n\nVocê abre a primeira página. A sala inteira recebe um pouco de luz.")
fun chapterUnlocked(i:Int,s:GameState)=when(i){0->true;1->s.records.any{it.complete};2->s.assets.any{it.kind=="building"};3->s.level>=3;4->s.level>=5;5->s.level>=10;6->s.level>=15;7->s.level>=20;else->s.level>=30}

private val laterChapterTexts get()=listOf(
    "No bosque, fitas antigas prendem promessas aos galhos. Você reconhece a letra de alguém que quis aprender a tocar um instrumento. Outra fita menciona uma horta. Muitas não dizem nada: a chuva levou as palavras.\n\nUma criança recolhe as que caíram. Chama-se Nara.\n\n— Preciso devolver tudo às árvores? — pergunta.\n\nVocê a ajuda a separar as fitas que ainda podem ser usadas. Algumas se tornam laços para mudas novas.\n\nO Cronista anota o nome de Nara e prende uma fita sem palavras ao caderno. Não pergunta por que as outras foram deixadas no chão.",
    "Além das montanhas, uma mulher desenha um mapa sem estradas. Sobre a mesa, há somente pontos azuis.\n\n— São lugares onde alguém parou para respirar — explica. — Estradas já existem em mapas demais.\n\nEla se chama Ione e procura o Santuário do Equilíbrio. Você oferece água. Ela oferece um lugar ao lado da fogueira.\n\nAo amanhecer, um ponto novo surge no papel. Ione escreve o nome que você deu àquela pequena pausa.\n\nPela primeira vez, você percebe que descansar também pode deixar uma marca no mundo.",
    "A fortaleza tem um portão enorme e uma dobradiça quebrada. Você empurra. Nada. Empurra de novo, até ouvir o Cronista rir baixinho.\n\n— Há anos tentamos vencer esse portão. Nunca pensamos em consertá-lo.\n\nNa forja, a peça leva tempo. Darian exige as medidas. Recusa a primeira peça: uma fissura atravessa o cobre. Na segunda tentativa, deixa você segurar a tenaz. Nara traz ferramentas. Ione segura a lanterna.\n\nQuando a porta finalmente se move, ninguém entra correndo. Do outro lado há um pátio coberto de flores.\n\nA vontade não era uma força para derrubar paredes. Era aquilo que reuniu mãos para cuidar de uma passagem.",
    "A névoa se afasta da vila sem anúncio. Uma manhã, da janela da biblioteca, você consegue ver o mar.\n\nO Cronista fecha o primeiro volume das Crônicas. A capa está gasta. Há manchas de chá e uma pétala entre duas páginas.\n\n— Terminamos? — você pergunta.\n\nEle olha para a praça. Nara ensina alguém a plantar. Ione deixa um mapa na fonte. Darian abre as janelas. Seren deixa um vaso no parapeito, onde o inverno partiu a pedra.\n\n— Este livro, sim.\n\nSobre a mesa, um caderno novo espera. Você não precisa abri-lo hoje. O sol já entrou, e existe uma cidade inteira para viver."
)
