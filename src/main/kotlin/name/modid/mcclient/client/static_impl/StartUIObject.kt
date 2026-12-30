package name.modid.mcclient.client.static_impl

import icyllis.modernui.ModernUI
import icyllis.modernui.core.Core


//
//  Штучка что-бы иметь доступ к основным контейнерам у виджетов а так же удобненький метод для инициализации всего UI.
//  Почему object? Потому что мне нужен синглтон, а код тут достаточно самодостаточный что-бы использовать object а не класс и ручной контроль сингла
//
object StartUIObject {
    private var isInit = false



    var messageScreenLayoutId: Int? = null
    var messageInterLayoutId: Int? = null
    var primaryMessageLayoutId: Int? = null

    var interactionScreenLayoutId: Int? = null

    var stripScreenLayoutId: Int? = null
    var descriptionScreenLayoutId: Int? = null

    fun friendlyInit() {
        if (!isInit) {
            init()
        }
    }




    //
    //  LinearLayout и подобнык лаяуты являются готовыми контейнерами под View-ы. Если знакомы с андроид разработкой - это оно и есть,
    //  или же можно сравнить с обычным контейнером из html
    //
    //  Конкретно тут происходит инициация всех контейнеров с кешированием их айди внутри реализации что-бы иметь возможность добавлять и удалять оттуда вьювы
    //
    private fun init() {
        val context = ModernUI.getInstance() ?: return

        Core.executeOnUiThread {
            MessageObject.init(context)

            InteractionObject.init(context)

            DescObject.init(context)

            StripObject.init(context)

            isInit = true

        }
    }
}