package maratmingazovr.ai.carsonella.world

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import maratmingazovr.ai.carsonella.Position
import maratmingazovr.ai.carsonella.chemistry.registry.AtomElement
import kotlin.test.Test
import kotlin.test.assertEquals

/** Удаление частицы возвращает материал в палитру: конечный слот растёт, бесконечный не меняется. */
class PaletteReturnTest {

    private val hydrogen = PaletteItem.Atom(AtomElement.HYDROGEN)

    // Тик не запускаем (start() не зовём): палитра меняется сразу, без него.
    private fun worldWith(count: Int) = World(CoroutineScope(Job())).apply { setInventory(mapOf(hydrogen to count)) }

    @Test
    fun unlimitedSlotStaysUnlimitedAfterRemoval() {
        val world = worldWith(UNLIMITED)
        world.spawnFromPalette(hydrogen, Position(100f, 100f))
        world.removeEntity(world.entities.single().id)
        assertEquals(UNLIMITED, world.palette.single().count)
    }

    @Test
    fun finiteSlotGetsMaterialBack() {
        val world = worldWith(2)
        world.spawnFromPalette(hydrogen, Position(100f, 100f))
        assertEquals(1, world.palette.single().count)
        world.removeEntity(world.entities.single().id)
        assertEquals(2, world.palette.single().count)
    }
}
