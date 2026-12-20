package br.com.ascend.aetheris

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.*
import java.time.*

/** 1.8 · Cobrança do dia: três avisos escalonados enquanto houver fios abertos. */
val defaultDemandTimes: List<LocalTime> = listOf(LocalTime.of(12, 0), LocalTime.of(18, 0), LocalTime.of(21, 30))
const val DEMAND_CHANNEL = "cobranca"
private const val DEMAND_PREFS = "ascend_demand"
private const val DEMAND_TIMES_KEY = "demand_times"
private const val DEMAND_REQUEST = 9100
private const val SETTLE_REQUEST = 9199

fun parseDemandTimes(raw: String?): List<LocalTime> = runCatching {
    val parts = raw!!.split(',').map { LocalTime.parse(it.trim()) }
    require(parts.size == 3); parts
}.getOrDefault(defaultDemandTimes)

fun demandTimes(context: Context): List<LocalTime> =
    parseDemandTimes(context.getSharedPreferences(DEMAND_PREFS, Context.MODE_PRIVATE).getString(DEMAND_TIMES_KEY, null))

fun saveDemandTimes(context: Context, times: List<LocalTime>) =
    context.getSharedPreferences(DEMAND_PREFS, Context.MODE_PRIVATE).edit().putString(DEMAND_TIMES_KEY, times.joinToString(",")).apply()

private fun openToday(s: GameState, today: String) = s.due(today).filter { s.record(it.id, today)?.complete != true }

fun demandText(stage: Int, s: GameState, today: String): Pair<String, String>? {
    val open = openToday(s, today)
    if (open.isEmpty()) return null
    val n = open.size
    return when (stage) {
        0 -> "O tear espera" to (if (n == 1) "1 fio aberto hoje." else "$n fios abertos hoje.")
        1 -> "A tarde cai" to "Faltam $n: ${open.joinToString(", ") { it.name }}."
        else -> {
            val (xp, coins) = pendingLoss(s, today)
            "A névoa chega à meia-noite" to (if (xp == 0L && coins == 0L) "Feche o dia antes da meia-noite." else "Se não tecer: −${-xp} XP, −${-coins} ◈.")
        }
    }
}

fun nextDemandTriggers(now: ZonedDateTime, times: List<LocalTime>): List<Pair<Int, ZonedDateTime>> =
    times.mapIndexed { i, t -> i to now.toLocalDate().atTime(t).atZone(now.zone) }.filter { it.second.isAfter(now) }

object Demands {
    private fun pending(context: Context, stage: Int) = PendingIntent.getBroadcast(
        context, DEMAND_REQUEST + stage,
        Intent(context, DemandReceiver::class.java).putExtra("stage", stage),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun cancelAll(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        (0..2).forEach { alarms.cancel(pending(context, it)) }
    }

    /** Agenda os estágios restantes de hoje; fechar o dia cancela todos. */
    fun schedule(context: Context, s: GameState, times: List<LocalTime> = demandTimes(context), now: ZonedDateTime = ZonedDateTime.now()) {
        cancelAll(context)
        if (lawState(s.ledger)?.active != true) {
            context.getSystemService(NotificationManager::class.java)?.cancel(DEMAND_REQUEST); return
        }
        if (openToday(s, now.toLocalDate().toString()).isEmpty()) return
        val alarms = context.getSystemService(AlarmManager::class.java)
        nextDemandTriggers(now, times).forEach { (stage, at) ->
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toInstant().toEpochMilli(), pending(context, stage))
        }
    }

    fun notify(context: Context, stage: Int, s: GameState, today: String) {
        val (title, body) = demandText(stage, s, today) ?: return
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(DEMAND_CHANNEL, "Cobrança do dia", NotificationManager.IMPORTANCE_HIGH))
        val open = PendingIntent.getActivity(context, DEMAND_REQUEST, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        nm.notify(DEMAND_REQUEST, Notification.Builder(context, DEMAND_CHANNEL).setSmallIcon(R.drawable.ic_ascend)
            .setContentTitle(title).setContentText(body).setStyle(Notification.BigTextStyle().bigText(body))
            .setContentIntent(open).setAutoCancel(true).build())
    }
}

/** Virada do dia: aplica a Lei às 00:05 e reprograma a cobrança do novo dia. */
object DaySettle {
    fun schedule(context: Context, now: ZonedDateTime = ZonedDateTime.now()) {
        val at = now.toLocalDate().plusDays(1).atTime(0, 5).atZone(now.zone)
        val pending = PendingIntent.getBroadcast(context, SETTLE_REQUEST, Intent(context, DaySettleReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toInstant().toEpochMilli(), pending)
    }
}

private fun runWithRepository(receiver: BroadcastReceiver, context: Context, block: suspend (GameRepository) -> Unit) {
    val pending = receiver.goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try { block((context.applicationContext as AscendApp).repository) } finally { pending.finish() }
    }
}

class DemandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = runWithRepository(this, context) { repo ->
        repo.settle()
        repo.state.value?.let { Demands.notify(context, intent.getIntExtra("stage", 0), it, today()) }
    }
}

class DaySettleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = runWithRepository(this, context) { repo ->
        repo.settle()
        DaySettle.schedule(context)
    }
}
