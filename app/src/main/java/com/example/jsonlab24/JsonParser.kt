package com.example.jsonlab24

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object JsonParser {

    // Создание экземпляра Moshi
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // Адаптер для корневого объекта
    private val adapter = moshi.adapter(
        SessionResponse::class.java
    )

    // Чтение JSON-файла из ресурсов
    fun readJson(context: Context): String {

        return context.resources
            .openRawResource(R.raw.data)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
    }

    // Десериализация: JSON -> объекты Kotlin
    fun parseJson(json: String): SessionResponse {

        return adapter.fromJson(json)
            ?: throw IllegalArgumentException(
                "JSON не содержит данных"
            )
    }

    // Сериализация: объекты Kotlin -> JSON
    fun toJson(sessions: List<Session>): String {

        val response = SessionResponse(
            sessions = sessions,
            total = sessions.size
        )

        // Форматирование JSON с отступами
        return adapter.indent("  ").toJson(response)
    }
}