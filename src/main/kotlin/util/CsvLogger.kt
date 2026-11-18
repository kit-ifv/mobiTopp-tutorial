package util

import kotlin.io.path.Path
import kotlin.io.path.bufferedWriter
import kotlin.io.path.createDirectories

private const val SEPARATOR = ";"

fun <T> Sequence<T>.logAsCsv(name: String, vararg columns: String, block: CsvRow.(T) -> Unit) =
    logCsv(this, name, *columns, block = block)

/**
 * Writes [data] to the csv file [name] (".csv" is appended if missing, parent directories are created).
 *
 * The first line contains the [columns]. Then [block] is applied to every element of [data] in sequence,
 * each execution of [block] produces one row: values are added with [CsvRow.log], which may be called several times.
 * Logging more values than [columns] fails, missing values are left empty, rows without any value are skipped.
 *
 * ```
 * logCsv(myData, "results/mycsvfilename", "id", "data1", "res") { d ->
 *     log(d.id, d.data, d.value)
 * }
 * ```
 */
fun <T> logCsv(data: Sequence<T>, name: String, vararg columns: String, block: CsvRow.(T) -> Unit) {
    require(columns.isNotEmpty()) { "Cannot log csv '$name' without columns!" }

    val path = Path(if (name.endsWith(".csv")) name else "$name.csv")
    path.toAbsolutePath().parent?.createDirectories()

    path.bufferedWriter().use { writer ->
        writer.appendLine(columns.joinToString(SEPARATOR) { escape(it) })

        val row = CsvRow(columns)
        data.forEach { element ->
            row.clear()
            row.block(element)
            if (row.hasValues) {
                writer.appendLine(row.toLine())
            }
        }
    }
}

/**
 * Scope of a single csv row in [logCsv].
 */
class CsvRow internal constructor(private val columns: Array<out String>) {
    private val values = ArrayList<Any?>(columns.size)

    internal val hasValues get() = values.isNotEmpty()

    /** Appends [values] to the current row, `null` is written as empty cell. */
    fun log(vararg values: Any?) {
        require(this.values.size + values.size <= columns.size) {
            "Cannot log ${values.size} value(s) ${values.toList()}: the row already contains ${this.values.size} " +
                "value(s) ${this.values} and only has ${columns.size} columns ${columns.toList()}."
        }
        this.values.addAll(values)
    }

    internal fun clear() = values.clear()

    internal fun toLine() = columns.indices.joinToString(SEPARATOR) { index ->
        escape(values.getOrNull(index)?.toString() ?: "")
    }
}

/** Quotes [value] if it contains the separator, quotes or line breaks. */
private fun escape(value: String): String =
    if (value.contains(SEPARATOR) || value.contains('"') || value.contains('\n') || value.contains('\r')) {
        "\"" + value.replace("\"", "\"\"") + "\""
    } else {
        value
    }
