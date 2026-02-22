# language: ru
Функционал: Проверка API current-city.php

  @all @task6
  Структура сценария: Запрос возвращает правильный город при наличии кук
    Когда отправляю GET-запрос на "https://www.invitro.ru/local/ajax/current-city.php?CODE=<code>" с моими куками
    Тогда статус-код ответа равен 200
    И тело ответа содержит "moscow"

    Примеры:
      | code        |
      | bajmak      |
      | moscow      |
      | london      |
      | nonexistent |