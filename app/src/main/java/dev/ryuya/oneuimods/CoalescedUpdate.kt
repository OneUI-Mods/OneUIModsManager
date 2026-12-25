package dev.ryuya.oneuimods

import java.util.concurrent.atomic.AtomicBoolean

/** 連続した通知を一回の描画にまとめる。描画中の変更は次の描画に回す。 */
internal class CoalescedUpdate(
    private val post: (Runnable) -> Unit,
    private val render: () -> Unit,
) {
    private val pending = AtomicBoolean()
    private val task = Runnable {
        pending.set(false)
        render()
    }

    fun request() {
        if (pending.compareAndSet(false, true)) post(task)
    }
}
