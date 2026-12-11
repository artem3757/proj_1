class GameState {
    // начальные значения
    var oxygen:Int = 100
        private set

    var energy:Int = 10
        private set

    var hullIntegrity:Int = 0
        private set

    var electronicsIntegrity:Int = 0
        private set

    val readiness:Int
        get()=(hullIntegrity+electronicsIntegrity)/2

    // ф-ции "возможно ли потратить" и "потратить"
    private fun canSpend(
        oxygenCost: Int,
        energyCost: Int
    ): Boolean {
        return oxygen >= oxygenCost && energy >= energyCost
    }

    private fun spend(
        oxygenCost: Int,
        energyCost: Int
    ) {
        oxygen -= oxygenCost
        energy -= energyCost
    }

    // действия
    fun repairHull(): Boolean {

        if (!canSpend(10, 2)) {
            return false
        }

        spend(10, 2)

        hullIntegrity = (hullIntegrity + 35).coerceAtMost(100)

        return true
    }

    fun repairElectronics(): Boolean {

        if (!canSpend(15, 3)) {
            return false
        }

        spend(15, 3)

        electronicsIntegrity = (electronicsIntegrity + 35).coerceAtMost(100)

        return true
    }

    fun rest(): Boolean {

        if (!canSpend(5,0)) {
            return false
        }

        spend(5,0)

        energy = (energy + 4).coerceAtMost(10)

        return true
    }

    // для событий
    fun changeOxygen(amount: Int) {
        oxygen = (oxygen + amount).coerceIn(0, 100)
    }

    fun changeEnergy(amount: Int) {
        energy = (energy + amount).coerceIn(0, 10)
    }

    fun changeHullIntegrity(amount: Int) {
        hullIntegrity = (hullIntegrity + amount).coerceIn(0, 100)
    }

    fun changeElectronicsIntegrity(amount: Int) {
        electronicsIntegrity = (electronicsIntegrity + amount).coerceIn(0, 100)
    }

    // проверка, остались ли ресурсы
    fun hasLostResources(): Boolean {
        return oxygen <= 0 || energy <= 0
    }

}
// заготовка для событий
abstract class StationEvent(
    val title: String,
    val description: String,
    val comment: String? = null
) {
    abstract fun apply(state:GameState)
}

// заготовка фиксированных событий
class FixedEvent(
    title: String,
    description: String,
    comment: String? = null,
    private val oxygenChange: Int = 0,
    private val energyChange: Int = 0,
    private val hullChange: Int = 0,
    private val electronicsChange: Int = 0
) : StationEvent(title, description, comment) {

    override fun apply(state: GameState) {

        state.changeOxygen(oxygenChange)
        state.changeEnergy(energyChange)
        state.changeHullIntegrity(hullChange)
        state.changeElectronicsIntegrity(electronicsChange)
    }
}

// заготовка условных событий - список параметров
enum class StationParameter {
    OXYGEN,
    ENERGY,
    HULL_INTEGRITY,
    ELECTRONICS_INTEGRITY
}

// заготовка условных событий
class ConditionalEvent(
    title: String,
    description: String,
    comment: String? = null,
    private val checkedParameter: StationParameter,
    private val threshold: Int,
    private val affectedParameter: StationParameter,
    private val changeWhenLow: Int,
    private val changeWhenEnough: Int

) : StationEvent(title, description, comment) {

    // получение проверяемого показателя
    private fun getValue(state: GameState): Int {
        return when (checkedParameter) {

            StationParameter.OXYGEN -> state.oxygen
            StationParameter.ENERGY -> state.energy
            StationParameter.HULL_INTEGRITY -> state.hullIntegrity
            StationParameter.ELECTRONICS_INTEGRITY -> state.electronicsIntegrity
        }
    }

    // изменяем нужный показатель
    private fun changeValue(state: GameState, amount: Int) {
        when (affectedParameter) {

            StationParameter.OXYGEN -> state.changeOxygen(amount)
            StationParameter.ENERGY -> state.changeEnergy(amount)
            StationParameter.HULL_INTEGRITY -> state.changeHullIntegrity(amount)
            StationParameter.ELECTRONICS_INTEGRITY -> state.changeElectronicsIntegrity(amount)
        }
    }

    override fun apply(state: GameState) {

        val currentValue = getValue(state)
        // выбор - условие
        val change = if (currentValue < threshold) {
            changeWhenLow
        } else {
            changeWhenEnough
        }
        // вызов функции для изменения
        changeValue(state, change)
        // оформление вывода
        val effectText = if (change > 0) "+$change" else "$change"
        println("Изменение показателя: $effectText")
    }
}
// события
fun createEvents(): List<StationEvent> {
    return listOf(
        // фиксированные

        FixedEvent(
            title = "Запасной баллон",
            description = "В тех. отсеке найден резервный баллон кислорода",
            oxygenChange = 8,
            comment = "Ох, смогу ещё продержаться..."
        ),

        FixedEvent(
            title = "Утечка кислорода",
            description = "Обнаружена небольшая трещина в трубе",
            oxygenChange = -5
        ),

        FixedEvent(
            title = "Усталость после ремонта",
            description = "Долгий ремонт отнял у космонавта силы",
            energyChange = -1,
            comment = "Как же я устал"
        ),

        FixedEvent(
            title = "Переход в нормальный режим работы",
            description = "Компьютер станции перевёл компонент электроники в штатный режим",
            electronicsChange = 5
        ),

        FixedEvent(
            title = "Обломки!",
            description = "Корабль столкнулся с космическими обломками",
            hullChange = -10,
            comment = "Ёмое"
        ),
        FixedEvent(
            title = "Сегодня ничего не произошло",
            description = "Может, это и к лучшему.."
        ),


        // условные

        ConditionalEvent(
            title = "Проверка запасов кислорода",
            description = "Космонавт проверяет запас воздуха",

            checkedParameter = StationParameter.OXYGEN,
            threshold = 35,

            affectedParameter = StationParameter.OXYGEN,

            changeWhenLow = 10,
            changeWhenEnough = -3
        ),

        ConditionalEvent(
            title = "Мысли о шансе выбраться",
            description = "Космонавт оценивает свои шансы выбраться из этой ситуации",

            checkedParameter = StationParameter.ENERGY,
            threshold = 3,

            affectedParameter = StationParameter.ENERGY,

            changeWhenLow = -1,
            changeWhenEnough = 1
        ),

        ConditionalEvent(
            title = "Сбой",
            description = "Главный компьютер сбоит",

            checkedParameter = StationParameter.ELECTRONICS_INTEGRITY,
            threshold = 60,

            affectedParameter = StationParameter.ELECTRONICS_INTEGRITY,

            changeWhenLow = 10,
            changeWhenEnough = -8
        ),

        ConditionalEvent(
            title = "Проверка электроники",
            description = "Космонавту приходится проверять и вручную переключать системы станции",

            checkedParameter = StationParameter.ELECTRONICS_INTEGRITY,
            threshold = 50,

            affectedParameter = StationParameter.ENERGY,

            changeWhenLow = -2,
            changeWhenEnough = -1
        ),

        ConditionalEvent(
            title = "Серьезная пробоина",
            description = "Теперь шансов спастись очень мало",
            checkedParameter = StationParameter.OXYGEN,
            threshold = 60,
            affectedParameter = StationParameter.OXYGEN,
            changeWhenLow = -12,
            changeWhenEnough = -20
        )
    )
}

// история прохождения
data class DayRecord(
    val dayNumber: Int,
    val action: String,
    val eventTitle: String,

    val readinessBefore: Int,
    val readinessAfter: Int,

    val oxygenSpentByAction: Int,
    val energySpentByAction: Int,

    val comment: String? = null
) {

    val readinessChange: Int
        get() = readinessAfter - readinessBefore
}

// функция отображенния состояния станции в консоли
fun printStatus(state: GameState) {

    println("_________Состояние станции__________")

    println("Кислород: ${state.oxygen}")
    println("Энергия космонавта: ${state.energy}")

    println("Целостность корпуса: ${state.hullIntegrity}%")
    println("Исправность электроники: ${state.electronicsIntegrity}%")

    println("Готовность к стыковке: ${state.readiness}/100")

    println("____________________________________")
}

// основная функция
fun main() {

    val state = GameState()

    val events = createEvents()

    val history = mutableListOf<DayRecord>()

    println("____________________________________")
    println("_________7 дней до стыковки_________")
    println("____________________________________")

    println("Космическая станция повреждена,")
    println("помощь уже в пути: спасательный корабль прибудет через 7 дней.")
    println("Тебе нужно восстановить корпус и электронику.")
    println("Подготовь станцию к стыковке!")

    //цикл дней
    for (day in 1..7) {

        println()
        println("_____________ День $day _______________")

        if (state.oxygen < 5) {
            println("Недостаточно кислорода даже для отдыха!")
            break
        }

        printStatus(state)

        val readinessBefore = state.readiness

        var actionName = ""
        var oxygenSpent = 0
        var energySpent = 0

        var actionDone = false

        // действия
        while (!actionDone) {

            println()
            println("Выбери действие:")

            println("1. Отдохнуть (+4 энергии, -5 кислорода)")
            println("2. Восстановить корпус (+50%, -15 кислорода, -2 энергии)")
            println("3. Восстановить электронику (+50%, -20 кислорода, -3 энергии)")

            print("Твой выбор: ")

            when (readLine()?.toIntOrNull()) {

                1 -> {

                    val energyWasFull = state.energy == 10

                    if (state.rest()) {

                        actionName = if (energyWasFull) {
                            "Отдых (без восстановления энергии)"
                        } else {
                            "Отдых"
                        }

                        oxygenSpent = 5
                        energySpent = 0

                        actionDone = true

                    } else {
                        println("Не хватает кислорода для отдыха!")
                    }
                }

                2 -> {

                    val hullWasFull = state.hullIntegrity == 100

                    if (state.repairHull()) {

                        actionName = if (hullWasFull) {
                            "Повторный ремонт корпуса без результата"
                        } else {
                            "Восстановление корпуса"
                        }

                        oxygenSpent = 15
                        energySpent = 2

                        actionDone = true

                    } else {
                        println("Не хватает кислорода или энергии!")
                    }
                }

                3 -> {

                    val electronicsWereFull =
                        state.electronicsIntegrity == 100

                    if (state.repairElectronics()) {

                        actionName = if (electronicsWereFull) {
                            "Повторный ремонт электроники без результата"
                        } else {
                            "Восстановление электроники"
                        }

                        oxygenSpent = 20
                        energySpent = 3

                        actionDone = true

                    } else {
                        println("Не хватает кислорода или энергии!")
                    }
                }

                else -> {
                    println("Неверный выбор! Введи 1, 2 или 3")
                }
            }
        }

        // проверка осталось ли у нас что то после действия
        if (state.hasLostResources()) {

            // запись в историю если ресурсов не осталось
            history.add(
                DayRecord(
                    dayNumber = day,
                    action = actionName,
                    eventTitle = "Событие не произошло",
                    readinessBefore = readinessBefore,
                    readinessAfter = state.readiness,
                    oxygenSpentByAction = oxygenSpent,
                    energySpentByAction = energySpent,
                    comment = "Ресурсы закончились после действия"
                )
            )

            println("Космонавт больше не может продолжать работу")
            break
        }

        // событие дня
        val event = events.random()
        println()
        println("Событие дня: ${event.title}")
        println(event.description)
        event.apply(state)

        // особое правило мира:
        println("Повреждённая система подачи воздуха: кислород -2")
        state.changeOxygen(-2)

        val readinessAfter = state.readiness

        history.add(
            DayRecord(
                dayNumber = day,
                action = actionName,
                eventTitle = event.title,
                readinessBefore = readinessBefore,
                readinessAfter = readinessAfter,
                oxygenSpentByAction = oxygenSpent,
                energySpentByAction = energySpent,
                comment = event.comment
            )
        )

        // проверка хватает ли ресурсов дальше и проверка не победили ли мы
        if (state.hasLostResources()) {
            println("Нехватка ресурсов! Станция не готова")
            break
        }

        if (state.readiness >= 100) {
            println("Станция полностью готова к стыковке!")
            break
        }

    }
    // после всех дней

    // проверка на победу после всех дней или break,
    // если victory == 1 то выводится текст победы, если 0 - текст поражения
    val victory =
        state.readiness >= 100 && !state.hasLostResources()

    if (victory) {
        println("____________________________________")
        println("______________ПОБЕДА!_______________")
        println("____________________________________")
        println("Станция полностью восстановлена!")
        println("Спасательный корабль успешно пристыковался,")
        println("космонавт и станция спасены!")

    } else {

        println()
        println("____________________________________")
        println("_____________ПОРАЖЕНИЕ!_____________")
        println("____________________________________")
        println("Станция не смогла подготовиться к стыковке")
        println("Спасательный корабль не может пристыковаться")
        println("Миссия провалена")
    }

    gameEnd(history, state)

}


// история прохождения
fun gameEnd(history: List<DayRecord>, state: GameState) {
    println()
    println("История прохождения:")
    // перечисление всех дней
    for (day in history) {
        println()
        println("День ${day.dayNumber}")
        println("Действие ${day.action}")
        println("Событие ${day.eventTitle}")
        println("Изменение готовности ${day.readinessChange}")

    }

    // поиск худшего и лучшего дней
    val bestDay = history.maxBy {it.readinessChange}
    val badDay = history.minBy {it.readinessChange}
    println()
    println()
    println("Результаты")
    println("Лучший день - ${bestDay.dayNumber}, готовность изменилась на ${bestDay.readinessChange}")
    println("Худший день - ${badDay.dayNumber}, готовность изменилась на ${badDay.readinessChange}")

    // подсчет затрат и затраты
    val oxygenSpent = history.sumOf {it.oxygenSpentByAction} + (history.size *2)
    val energySpent = history.sumOf {it.energySpentByAction}
    println()
    println("Затраты")
    println("Потрачено кислорода : ${oxygenSpent}")
    println("Энергия, потраченная на ремонт : ${energySpent}")
    println()
    println("Остаток кислорода: ${state.oxygen}, остаток энергии: ${state.energy}")

}





































