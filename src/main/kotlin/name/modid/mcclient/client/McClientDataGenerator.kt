package name.modid.mcclient.client

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator

class McClientDataGenerator : DataGeneratorEntrypoint {

    //
    //  Я, честно, хуй знает зачем оно надо, но судя по докам если когда-то у меня дойдут руки до локализации оно мне пригодилось бы
    //

    override fun onInitializeDataGenerator(fabricDataGenerator: FabricDataGenerator) {
        val pack = fabricDataGenerator.createPack()
    }
}
