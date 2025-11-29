package com.mercadoapp.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mercadoapp.data.model.Product
import com.mercadoapp.data.model.ShoppingSession

/**
 * A classe principal do banco de dados do Room.
 *
 * @property ProductDao O DAO para operações de produtos.
 * @property ShoppingSessionDao O DAO para operações de sessão de compras.
 */
@Database(
    entities = [Product::class, ShoppingSession::class],
    version = 3, // Incrementada para 3 - adiciona campo name
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun shoppingSessionDao(): ShoppingSessionDao

    companion object {
        const val DATABASE_NAME = "mercado_app_db"

        /**
         * Migração da versão 1 para versão 2.
         * Adiciona novos campos à tabela shopping_sessions.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Criar tabela temporária com a nova estrutura
                db.execSQL("""
                    CREATE TABLE shopping_sessions_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        mode TEXT NOT NULL DEFAULT 'ACCUMULATE',
                        budgetAmount REAL,
                        totalSpent REAL NOT NULL DEFAULT 0.0,
                        startedAt INTEGER NOT NULL,
                        completedAt INTEGER,
                        isCompleted INTEGER NOT NULL DEFAULT 0
                    )
                """)

                // Copiar dados da tabela antiga para a nova
                db.execSQL("""
                    INSERT INTO shopping_sessions_new (id, mode, budgetAmount, totalSpent, startedAt, completedAt, isCompleted)
                    SELECT 
                        id, 
                        'ACCUMULATE' as mode,
                        NULL as budgetAmount,
                        COALESCE(totalAmount, 0.0) as totalSpent,
                        date as startedAt,
                        CASE WHEN isCompleted = 1 THEN date ELSE NULL END as completedAt,
                        isCompleted
                    FROM shopping_sessions
                """)

                // Remover tabela antiga
                db.execSQL("DROP TABLE shopping_sessions")

                // Renomear tabela nova
                db.execSQL("ALTER TABLE shopping_sessions_new RENAME TO shopping_sessions")
            }
        }

        /**
         * Migração da versão 2 para versão 3.
         * Adiciona campo 'name' para permitir renomear listas.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE shopping_sessions ADD COLUMN name TEXT DEFAULT NULL")
            }
        }
    }
}