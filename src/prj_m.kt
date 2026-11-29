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










































