package hu.bme.aut.android.xpedicio.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Fired by [NagScheduler]: posts a taunt if habits are left today, then plans the next one. */
class NagReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun nagger(): Nagger
        fun nagScheduler(): NagScheduler
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderConstants.ACTION_NAG) return
        val dependencies = EntryPointAccessors.fromApplication(
            context.applicationContext,
            Dependencies::class.java,
        )
        val pendingResult = goAsync()
        scope.launch {
            try {
                if (dependencies.nagger().nagIfDue()) dependencies.nagScheduler().scheduleNext()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
