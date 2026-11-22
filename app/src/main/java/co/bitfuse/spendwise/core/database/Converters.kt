package co.bitfuse.spendwise.core.database

import androidx.room.TypeConverter
import java.math.BigDecimal

/**
 * Room can only store simple types (numbers, text, blobs). A TypeConverter
 * tells it how to store anything else, here BigDecimal money (Phase 8).
 *
 * Stored as TEXT ("84.20"), NOT as a REAL: a REAL column is a Double again,
 * and would bring back the rounding errors BigDecimal exists to avoid.
 * Trade-off: SQL can't SUM() a TEXT column, but the server does the maths now.
 */
class Converters {
    @TypeConverter
    fun bigDecimalToText(value: BigDecimal?): String? = value?.toPlainString()

    @TypeConverter
    fun textToBigDecimal(value: String?): BigDecimal? = value?.let { BigDecimal(it) }
}
