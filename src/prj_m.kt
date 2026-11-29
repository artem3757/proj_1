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

        if (!canSpend(15, 2)) {
            return false
        }

        spend(15, 2)

        hullIntegrity = (hullIntegrity + 50).coerceAtMost(100)

        return true
    }

    fun repairElectronics(): Boolean {

        if (!canSpend(20, 3)) {
            return false
        }

        spend(20, 3)

        electronicsIntegrity = (electronicsIntegrity + 50).coerceAtMost(100)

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
            description = "Компьютер станции улучшил перевёл компонент электроники в штатный режим",
            electronicsChange = 5
        ),


        // УСЛОВНЫЕ СОБЫТИЯ

        ConditionalEvent(
            title = "Проверка запасов кислорода",
            description = "Космонавт проверяет запас воздуха.",

            checkedParameter = StationParameter.OXYGEN,
            threshold = 35,

            affectedParameter = StationParameter.OXYGEN,

            changeWhenLow = 10,
            changeWhenEnough = -3
        ),

        ConditionalEvent(
            title = "Проверка сил космонавта",
            description = "Космонавт оценивает своё состояние и находит запас личного пайка.",

            checkedParameter = StationParameter.ENERGY,
            threshold = 3,

            affectedParameter = StationParameter.ENERGY,

            changeWhenLow = 2,
            changeWhenEnough = -1
        ),

        ConditionalEvent(
            title = "Проверка герметичности корпуса",
            description = "Система проверяет целостность внешнего корпуса.",

            checkedParameter = StationParameter.HULL_INTEGRITY,
            threshold = 50,

            affectedParameter = StationParameter.OXYGEN,

            changeWhenLow = -6,
            changeWhenEnough = -2
        ),

        ConditionalEvent(
            title = "Проверка электроники",
            description = "Космонавту приходится проверять и вручную переключать системы станции.",

            checkedParameter = StationParameter.ELECTRONICS_INTEGRITY,
            threshold = 50,

            affectedParameter = StationParameter.ENERGY,

            changeWhenLow = -2,
            changeWhenEnough = -1
        )
    )
}
//







































