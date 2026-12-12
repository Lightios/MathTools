package pl.michal_cyran.math_tools.resource

import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mathtools.composeapp.generated.resources.Res
import sun.rmi.server.Dispatcher
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

data class ResourceEntry(
    val name: String,
    val fileName: String,
)

class ResourceRepository {
    private val entries = listOf(
        ResourceEntry("Trygonometria trójkąt prostokątny", "trygonometria_trojkat_prostokatny"),
        ResourceEntry("Tabela wartości funkcji trygonometrycznych", "tabela_wartosci_funkcji_trygonometrycznych"),
        ResourceEntry("Trójkąt", "trojkat"),
        ResourceEntry("Trójkąt równoboczny", "trojkat_rownoboczny"),
        ResourceEntry("Twierdzenie sinusów", "twierdzenie_sinusow"),
        ResourceEntry("Twierdzenie cosinusów", "twierdzenie_cosinusow"),
        ResourceEntry("Funkcja liniowe równanie kierunkowe prostej", "funkcja_liniowa_rownanie_kierunkowe_prostej"),
        ResourceEntry("Graniastosłup", "graniastoslup"),
        ResourceEntry("Kula", "kula"),
        ResourceEntry("Logarytmy", "logarytmy"),
        ResourceEntry("Ostrosłup", "ostroslup"),
        ResourceEntry("Potegi", "potegi"),
        ResourceEntry("Proste prostopadłe", "proste_prostopadle"),
        ResourceEntry("Proste rownolegle", "proste_rownolegle"),
        ResourceEntry("Prostopadłościan", "prostopadloscian"),
        ResourceEntry("Romb", "romb"),
        ResourceEntry("Równoległobok", "równoległobok"),
        ResourceEntry("Stozek", "stozek"),
        ResourceEntry("Trapez", "trapez"),
        ResourceEntry("Walec", "walec"),
        ResourceEntry("Wierzchołek P i Q", "wierzcholek_p_i_q"),
        ResourceEntry("Wzory skróconego mnożenia", "wzory_skroconego_mnozenia"),
        ResourceEntry("x1 x2", "x1_x2"),
    )


    fun getAll(): List<ResourceEntry> = entries

    /** Blocking – call from a background dispatcher. */
    suspend fun loadImage(
        entry: ResourceEntry,
        dispatcher: CoroutineDispatcher = Dispatchers.IO
    ): BufferedImage = withContext(dispatcher) {
        Res.readBytes("files/${entry.fileName}.png").decodeToImageBitmap().toAwtImage()
    }
}
