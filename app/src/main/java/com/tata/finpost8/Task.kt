package com.tata.finpost8

data class Task(
    val id: String? = null,
    val title: String? = null,
    val desc: String? = null,
    val deadline: String? = null,
    val done: Boolean = false
)
