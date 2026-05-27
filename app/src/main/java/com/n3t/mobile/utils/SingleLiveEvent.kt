package com.n3t.mobile.utils

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import java.util.concurrent.atomic.AtomicBoolean

/** Mo ta vai tro cua SingleLiveEvent trong module hien tai. */
class SingleLiveEvent<T> : MutableLiveData<T>() {
    private val pending = AtomicBoolean(false)

    /** Xu ly nghiep vu cua ham observe. */
    override fun observe(owner: LifecycleOwner, observer: Observer<in T>) {
        super.observe(owner) { t ->
            if (pending.compareAndSet(true, false)) {
                observer.onChanged(t)
            }
        }
    }

    /** Xu ly nghiep vu cua ham setValue. */
    override fun setValue(value: T?) {
        pending.set(true)
        super.setValue(value)
    }

    // Optional helper for void-type events
    /** Xu ly nghiep vu cua ham call. */
    fun call() {
        value = null
    }
}

