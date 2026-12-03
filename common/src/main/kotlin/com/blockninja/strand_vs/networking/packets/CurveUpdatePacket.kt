package com.blockninja.strand_vs.networking.packets

import com.blockninja.strand_vs.util.SplineUtil

data class CurveUpdatePacket(val newCurve: SplineUtil.Spline)