package it.dos.doubtini.data.local

import androidx.sqlite.db.SupportSQLiteDatabase

/** Supplementary constraints for schema version 1. Keep changes versioned with Room migrations. */
internal object SchemaGuards {
    private fun uuid(column: String): String {
        val value = "NEW.$column"
        return """(
            length($value) = 36 AND substr($value, 9, 1) = '-' AND
            substr($value, 14, 1) = '-' AND substr($value, 19, 1) = '-' AND
            substr($value, 24, 1) = '-' AND length(replace($value, '-', '')) = 32 AND
            replace($value, '-', '') NOT GLOB '*[^0-9a-f]*'
        )"""
    }

    private val timestamps = """
        typeof(NEW.created_at) = 'integer' AND typeof(NEW.updated_at) = 'integer' AND
        NEW.updated_at >= NEW.created_at
    """
    private val nonBlankName = """
        length(trim(NEW.name, char(9,10,11,12,13,28,29,30,31,32,160,5760,
            8192,8193,8194,8195,8196,8197,8198,8199,8200,8201,8202,8232,8233,8239,8287,12288))) > 0
    """
    private val product = """
        ${uuid("id")} AND $timestamps AND $nonBlankName AND
        NEW.category IN ('COCKTAIL','WINE','BEER','SPIRIT','NON_ALCOHOLIC','OTHER') AND
        (NEW.category IN ('WINE','BEER','SPIRIT','NON_ALCOHOLIC') OR NEW.producer IS NULL) AND
        (NEW.category = 'COCKTAIL' OR NEW.ingredients IS NULL) AND
        (NEW.category = 'WINE' OR NEW.vintage IS NULL) AND
        (NEW.category IN ('WINE','NON_ALCOHOLIC') OR NEW.product_subtype IS NULL) AND
        (NEW.category = 'BEER' OR NEW.style IS NULL) AND
        (NEW.category = 'SPIRIT' OR NEW.aging IS NULL) AND
        (NEW.category = 'OTHER' OR NEW.notes IS NULL)
    """
    private val venue = """
        ${uuid("id")} AND $timestamps AND $nonBlankName AND
        ((NEW.latitude IS NULL AND NEW.longitude IS NULL) OR
         (NEW.latitude IS NOT NULL AND NEW.longitude IS NOT NULL AND
          NEW.latitude BETWEEN -90 AND 90 AND NEW.longitude BETWEEN -180 AND 180))
    """
    private val experience = """
        ${uuid("id")} AND $timestamps AND
        typeof(NEW.consumed_at) = 'integer' AND
        typeof(NEW.rating) = 'integer' AND NEW.rating BETWEEN 2 AND 10 AND
        (NEW.price_cents IS NULL OR (typeof(NEW.price_cents) = 'integer' AND NEW.price_cents >= 0))
    """

    fun install(db: SupportSQLiteDatabase) {
        mapOf("products" to product, "venues" to venue, "experiences" to experience)
            .forEach { (table, condition) ->
                listOf("INSERT", "UPDATE").forEach { operation ->
                    db.execSQL("""
                        CREATE TRIGGER IF NOT EXISTS ${table}_validate_${operation.lowercase()}
                        BEFORE $operation ON $table WHEN NOT ($condition)
                        BEGIN SELECT RAISE(ABORT, 'Invalid record'); END
                    """)
                }
                db.execSQL("""
                    CREATE TRIGGER IF NOT EXISTS ${table}_immutable_identity
                    BEFORE UPDATE ON $table
                    WHEN NEW.id IS NOT OLD.id OR NEW.created_at IS NOT OLD.created_at
                    BEGIN SELECT RAISE(ABORT, 'Immutable identity'); END
                """)
                // Also block INSERT OR REPLACE: it could otherwise silently cascade/delete history.
                db.execSQL("""
                    CREATE TRIGGER IF NOT EXISTS ${table}_no_replace
                    BEFORE INSERT ON $table WHEN EXISTS (SELECT 1 FROM $table WHERE id = NEW.id)
                    BEGIN SELECT RAISE(ABORT, 'Duplicate identity'); END
                """)
            }
        db.execSQL("""
            CREATE TRIGGER IF NOT EXISTS products_no_delete BEFORE DELETE ON products
            BEGIN SELECT RAISE(ABORT, 'Product deletion is not allowed'); END
        """)
        db.execSQL("""
            CREATE TRIGGER IF NOT EXISTS products_identification_immutable BEFORE UPDATE ON products
            WHEN NEW.category IS NOT OLD.category OR NEW.producer IS NOT OLD.producer OR
                NEW.ingredients IS NOT OLD.ingredients OR NEW.vintage IS NOT OLD.vintage OR
                NEW.product_subtype IS NOT OLD.product_subtype OR NEW.style IS NOT OLD.style OR
                NEW.aging IS NOT OLD.aging OR NEW.notes IS NOT OLD.notes
            BEGIN SELECT RAISE(ABORT, 'Product identification is immutable'); END
        """)
    }
}
