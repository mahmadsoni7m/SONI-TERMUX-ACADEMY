package tj.soni.termuxacademy.lessons

data class LessonCommand(
    val id: String,
    val command: String,
    val title: String,
    val explanation: String,
    val example: String
)

object Lesson01 {

    const val id = "lesson_01"

    const val title = "Шиносоӣ бо Termux"

    const val description =
        "Дар ин дарс фармонҳои асосии Termux-ро меомӯзем."

    val commands = listOf(

        LessonCommand(
            id = "pwd",
            command = "pwd",
            title = "Ҷойи ҳозира",
            explanation =
                "Фармони pwd нишон медиҳад, ки ҳоло дар кадом ҷузвдон қарор дорӣ.",
            example =
                "/data/data/com.termux/files/home"
        ),

        LessonCommand(
            id = "whoami",
            command = "whoami",
            title = "Номи корбар",
            explanation =
                "Фармони whoami номи корбареро нишон медиҳад, ки фармонҳоро иҷро мекунад.",
            example =
                "u0_a123"
        ),

        LessonCommand(
            id = "ls",
            command = "ls",
            title = "Рӯйхати файлҳо",
            explanation =
                "Фармони ls рӯйхати файлҳо ва ҷузвдонҳои ҷойи ҳозираро нишон медиҳад.",
            example =
                "storage"
        ),

        LessonCommand(
            id = "date",
            command = "date",
            title = "Сана ва вақт",
            explanation =
                "Фармони date сана ва вақти ҳозираи системаро нишон медиҳад.",
            example =
                "Fri Dec 4 13:00:00"
        )
    )
}
