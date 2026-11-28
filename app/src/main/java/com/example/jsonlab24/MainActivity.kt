package com.example.jsonlab24

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.moshi.JsonDataException
import java.io.IOException

class MainActivity : AppCompatActivity() {

    // Исходный изменяемый список всех записей
    private val sessions = mutableListOf<Session>()

    // Параметры фильтрации и сортировки
    private var minPrice: Int? = null
    private var descending = false

    // Элементы интерфейса
    private lateinit var container: LinearLayout
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvStatus: TextView
    private lateinit var tvResult: TextView
    private lateinit var tvJson: TextView

    private lateinit var etFilter: EditText
    private lateinit var etId: EditText
    private lateinit var etFilm: EditText
    private lateinit var etPrice: EditText
    private lateinit var etIs3d: EditText
    private lateinit var etHall: EditText
    private lateinit var etSeats: EditText
    private lateinit var etTimes: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createInterface()
        loadSessions()
    }

    // Создание интерфейса на Kotlin
    private fun createInterface() {

        val scrollView = ScrollView(this)
        scrollView.fitsSystemWindows = true

        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        scrollView.addView(container)
        setContentView(scrollView)

        addTitle("Сеансы кинотеатра")

        tvStatus = TextView(this)
        container.addView(tvStatus)

        etFilter = addInput(
            "Цена строго больше",
            numeric = true
        )

        addButton("Фильтровать") {
            filterSessions()
        }

        addButton("Сортировать по убыванию") {
            descending = true
            renderSessions()
        }

        addButton("Сбросить фильтр и сортировку") {
            minPrice = null
            descending = false
            etFilter.text.clear()
            renderSessions()
        }

        // RecyclerView для списка сеансов
        recyclerView = RecyclerView(this).apply {

            layoutManager =
                LinearLayoutManager(this@MainActivity)

            isNestedScrollingEnabled = false

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        container.addView(recyclerView)

        addButton("Минимальная стоимость") {
            showMinimum()
        }

        addButton("Группировка 3D и 2D") {
            showGroups()
        }

        // Результаты вычислений
        tvResult = TextView(this).apply {
            textSize = 17f
            setPadding(0, dp(12), 0, dp(12))
        }

        container.addView(tvResult)

        addTitle("Добавление нового сеанса")

        etId = addInput("ID", numeric = true)
        etFilm = addInput("Название фильма")
        etPrice = addInput("Цена билета", numeric = true)
        etIs3d = addInput("3D: true или false")
        etHall = addInput("Номер зала", numeric = true)
        etSeats = addInput("Количество мест", numeric = true)
        etTimes = addInput("Время: 12:00, 18:30")

        addButton("Добавить запись") {
            addSession()
        }

        addButton("Преобразовать в JSON") {
            exportJson()
        }

        addTitle("Результат JSON")

        tvJson = TextView(this).apply {
            textSize = 13f
            typeface = android.graphics.Typeface.MONOSPACE
            setTextIsSelectable(true)
        }

        container.addView(tvJson)
    }

    // Загрузка JSON из файла
    private fun loadSessions() {

        try {

            val json = JsonParser.readJson(this)
            val response = JsonParser.parseJson(json)

            sessions.clear()
            sessions.addAll(response.sessions)

            renderSessions()

            // Проверка отсутствующего необязательного поля
            val missingTimes = sessions.count {
                it.times == null
            }

            if (missingTimes > 0) {
                tvResult.text =
                    "В $missingTimes записях время не указано"
            }

        } catch (e: IOException) {

            tvStatus.text =
                "Ошибка чтения или формата JSON: ${e.message}"

        } catch (e: JsonDataException) {

            tvStatus.text =
                "Некорректная структура JSON: ${e.message}"

        } catch (e: IllegalArgumentException) {

            tvStatus.text =
                "Ошибка данных: ${e.message}"
        }
    }

    // Отображение списка с учётом фильтра и сортировки
    private fun renderSessions() {

        var visibleSessions: List<Session> =
            sessions.toList()

        // Если фильтр задан, применяем его
        minPrice?.let { price ->

            visibleSessions = visibleSessions.filter {
                it.ticketPrice > price
            }
        }

        // Сортировка стоимости по убыванию
        if (descending) {

            visibleSessions =
                visibleSessions.sortedByDescending {
                    it.ticketPrice
                }
        }

        recyclerView.adapter =
            SessionAdapter(visibleSessions)

        tvStatus.text =
            if (visibleSessions.isEmpty()) {
                "Записи не найдены"
            } else {
                "Показано: ${visibleSessions.size} " +
                        "из ${sessions.size}"
            }

        // Результат фильтрации выводится также в TextView
        if (minPrice != null) {
            tvStatus.append(
                "\nЦена строго больше $minPrice ₽"
            )
        }
    }

    // Фильтрация по цене
    private fun filterSessions() {

        val price = etFilter.text.toString()
            .trim()
            .toIntOrNull()

        if (price == null || price < 0) {
            etFilter.error =
                "Введите корректное число"
            return
        }

        minPrice = price
        renderSessions()
    }

    // Поиск минимальной стоимости
    private fun showMinimum() {

        val minimum = sessions.minByOrNull {
            it.ticketPrice
        }

        tvResult.text = if (minimum != null) {

            """
                Минимальная стоимость:
                ${minimum.ticketPrice} ₽
                Фильм: ${minimum.film}
            """.trimIndent()

        } else {

            "Список сеансов пуст"
        }
    }

    // Группировка записей по полю is3d
    private fun showGroups() {

        val groups = sessions.groupBy {
            it.is3d
        }

        val count3d = groups[true]?.size ?: 0
        val count2d = groups[false]?.size ?: 0

        tvResult.text = """
            Количество записей:
            3D: $count3d
            2D: $count2d
            Всего: ${sessions.size}
        """.trimIndent()
    }

    // Добавление нового сеанса
    private fun addSession() {

        val id = etId.text.toString()
            .trim().toIntOrNull()

        val film = etFilm.text.toString().trim()

        val price = etPrice.text.toString()
            .trim().toIntOrNull()

        val is3d = etIs3d.text.toString()
            .trim().lowercase().toBooleanStrictOrNull()

        val hallNumber = etHall.text.toString()
            .trim().toIntOrNull()

        val seats = etSeats.text.toString()
            .trim().toIntOrNull()

        val times = etTimes.text.toString()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        // Проверка ID
        if (id == null || id <= 0) {
            etId.error = "Введите корректный ID"
            return
        }

        // Проверка уникальности ID
        if (sessions.any { it.id == id }) {
            etId.error = "Такой ID уже существует"
            return
        }

        // Проверка названия фильма
        if (film.isBlank()) {
            etFilm.error = "Введите название фильма"
            return
        }

        // Проверка стоимости
        if (price == null || price <= 0) {
            etPrice.error = "Введите корректную цену"
            return
        }

        // Проверка формата сеанса
        if (is3d == null) {
            etIs3d.error = "Введите true или false"
            return
        }

        // Проверка номера зала
        if (hallNumber == null || hallNumber <= 0) {
            etHall.error = "Введите номер зала"
            return
        }

        // Проверка количества мест
        if (seats == null || seats <= 0) {
            etSeats.error = "Введите количество мест"
            return
        }

        // Проверка времени в формате ЧЧ:ММ
        val timePattern = Regex(
            "([01][0-9]|2[0-3]):[0-5][0-9]"
        )

        if (
            times.isEmpty() ||
            times.any { !timePattern.matches(it) }
        ) {
            etTimes.error =
                "Введите время в формате 12:00, 18:30"
            return
        }

        // Создание нового объекта
        val newSession = Session(
            id = id,
            film = film,
            ticketPrice = price,
            is3d = is3d,
            hall = Hall(
                number = hallNumber,
                seats = seats
            ),
            times = times
        )

        // Добавление записи в общий список
        sessions.add(newSession)

        // Сброс фильтра, чтобы новая запись была видна
        minPrice = null
        etFilter.text.clear()

        renderSessions()

        tvResult.text =
            "Фильм «$film» успешно добавлен"

        // Вывод обновлённого JSON
        exportJson()

        // Очистка полей ввода
        etId.text.clear()
        etFilm.text.clear()
        etPrice.text.clear()
        etIs3d.text.clear()
        etHall.text.clear()
        etSeats.text.clear()
        etTimes.text.clear()
    }

    // Сериализация всего списка
    private fun exportJson() {

        try {

            val json = JsonParser.toJson(sessions)

            // Вывод JSON на экран
            tvJson.text = json

            // Вывод JSON в Logcat
            json.lineSequence().forEach { line ->
                Log.d("JSON_LAB", line)
            }

        } catch (e: IllegalArgumentException) {

            tvResult.text =
                "Ошибка сериализации: ${e.message}"
        }
    }

    // Вспомогательная функция создания поля ввода
    private fun addInput(
        hint: String,
        numeric: Boolean = false
    ): EditText {

        val input = EditText(this).apply {

            this.hint = hint
            setSingleLine(true)

            inputType = if (numeric) {
                InputType.TYPE_CLASS_NUMBER
            } else {
                InputType.TYPE_CLASS_TEXT
            }
        }

        container.addView(input)

        return input
    }

    // Вспомогательная функция создания кнопки
    private fun addButton(
        title: String,
        action: () -> Unit
    ) {

        val button = Button(this).apply {
            text = title
            setOnClickListener {
                action()
            }
        }

        container.addView(button)
    }

    // Создание заголовка
    private fun addTitle(title: String) {

        val textView = TextView(this).apply {
            text = title
            textSize = 22f
            setTypeface(
                null,
                android.graphics.Typeface.BOLD
            )
            setPadding(0, dp(16), 0, dp(12))
        }

        container.addView(textView)
    }

    // Преобразование dp в пиксели
    private fun dp(value: Int): Int {

        return (
                value * resources.displayMetrics.density
                ).toInt()
    }
}