package com.example.lab4city

data class Recommendation(
    val id: Int,
    val name: String,
    val description: String,
    val categoryId: Int
)

data class Category(
    val id: Int,
    val name: String
)

object LocalDataProvider {
    val categories = listOf(
        Category(1, "Кофейни"),
        Category(2, "Парки"),
        Category(3, "Рестораны"),
        Category(4, "Магазины")
    )

    val recommendations = listOf(
        Recommendation(1, "Coffee Hub", "Лучший кофе в центре. Уютная атмосфера и свежая выпечка.", 1),
        Recommendation(2, "Зеленый Парк", "Огромная лесная зона, идеально для пробежек и прогулок.", 2),
        Recommendation(3, "Пиццерия 24", "Настоящая итальянская пицца на тонком тесте.", 3),
        Recommendation(4, "Центральный Молл", "Самый большой торговый центр в городе.", 4),
        Recommendation(5, "Bean & Brew", "Тихое место для работы с ноутбуком.", 1)
    )
}