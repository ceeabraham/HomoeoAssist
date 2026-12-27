package com.homeoassist.ui

internal data class NavigationBackStack<T>(val entries: List<T>) {
    constructor(root: T) : this(listOf(root))

    val current: T get() = entries.last()
    val canGoBack: Boolean get() = entries.size > 1

    fun push(destination: T): NavigationBackStack<T> = copy(entries = entries + destination)

    fun pop(): NavigationBackStack<T> =
        if (canGoBack) copy(entries = entries.dropLast(1)) else this

    fun replaceCurrent(destination: T): NavigationBackStack<T> =
        copy(entries = entries.dropLast(1) + destination)
}
