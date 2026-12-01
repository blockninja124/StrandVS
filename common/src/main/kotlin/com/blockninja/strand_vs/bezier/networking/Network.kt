package com.blockninja.strand_vs.bezier.networking

import com.blockninja.strand_vs.StrandVSMod
import com.blockninja.strand_vs.bezier.BezierTest
import com.blockninja.strand_vs.bezier.networking.packets.CurveUpdatePacket
import com.fasterxml.jackson.annotation.JsonAutoDetect
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.cbor.databind.CBORMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.valkyrienskies.core.api.network.VsNetworkDirection
import org.valkyrienskies.mod.api.vsApi

object Network {
    val channel = vsApi.networkChannel(StrandVSMod.MOD_ID, version = 1)

    val PACKET_MAPPER: ObjectMapper = CBORMapper().registerKotlinModule().registerModule(JOMLSerializationModule()).apply {
        setVisibility(
            visibilityChecker
                .withFieldVisibility(JsonAutoDetect.Visibility.ANY)
                .withGetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withIsGetterVisibility(JsonAutoDetect.Visibility.NONE)
                .withSetterVisibility(JsonAutoDetect.Visibility.NONE)
        )
        configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }

    val CURVE_UPDATE = channel.message(
        "curve_update",
        vsApi.newCodec<CurveUpdatePacket>(
            { writer, packet -> writer.writeBytes(PACKET_MAPPER.writeValueAsBytes(packet)) },
            { reader -> PACKET_MAPPER.readValue(reader.readBytes(reader.remaining), CurveUpdatePacket::class.java) },
        ),
        VsNetworkDirection.TO_SERVER,
    )

    fun register() {
        CURVE_UPDATE.onReceiveFromClient { packet, player ->
            BezierTest.curve = packet.newCurve
        }
    }
}