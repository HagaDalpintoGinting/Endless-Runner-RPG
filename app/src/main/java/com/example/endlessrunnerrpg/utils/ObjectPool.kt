package com.example.endlessrunnerrpg.utils

/**
 * Object Pool Pattern untuk reuse object dan mengurangi garbage collection
 * Sangat penting untuk performance di mobile games
 *
 * Generic pool yang bisa digunakan untuk semua tipe GameObject
 */
class ObjectPool<T : GameObject>(
    private val factory: () -> T,
    private val maxSize: Int = 20
) {
    private val availableObjects = mutableListOf<T>()
    private val activeObjects = mutableListOf<T>()

    init {
        // Pre-populate pool dengan objects
        for (i in 0 until maxSize / 2) {
            availableObjects.add(factory())
        }
    }

    /**
     * Ambil object dari pool atau create baru jika pool kosong
     * @return Object yang siap digunakan
     */
    fun obtain(): T {
        val obj = if (availableObjects.isNotEmpty()) {
            availableObjects.removeAt(availableObjects.size - 1)
        } else {
            factory()
        }

        obj.isActive = true
        activeObjects.add(obj)
        return obj
    }

    /**
     * Kembalikan object ke pool untuk reuse
     * @param obj: object yang akan di-recycle
     */
    fun recycle(obj: T) {
        obj.isActive = false
        activeObjects.remove(obj)

        // Hanya simpan jika pool belum penuh
        if (availableObjects.size < maxSize) {
            availableObjects.add(obj)
        }
    }

    /**
     * Recycle semua inactive objects
     */
    fun recycleInactive() {
        val iterator = activeObjects.iterator()
        while (iterator.hasNext()) {
            val obj = iterator.next()
            if (!obj.isActive) {
                iterator.remove()
                if (availableObjects.size < maxSize) {
                    availableObjects.add(obj)
                }
            }
        }
    }

    /**
     * Get semua active objects
     */
    fun getActiveObjects(): List<T> = activeObjects

    /**
     * Clear semua objects
     */
    fun clear() {
        activeObjects.clear()
        availableObjects.clear()
    }

    /**
     * Get pool statistics untuk debugging
     */
    fun getStats(): String {
        return "Active: ${activeObjects.size}, Available: ${availableObjects.size}"
    }
}