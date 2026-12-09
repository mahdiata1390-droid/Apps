package com.nexora.app.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexora.app.data.prefs.GlassLevel

private val FloatingThreshold=10.dp
@Composable fun Modifier.liquidGlass(shape:Shape,tint:Color=Color.Transparent,elevation:Dp=0.dp):Modifier=if(elevation>FloatingThreshold)floatingGlass(shape,tint,elevation)else lightGlass(shape,tint)
@Composable fun Modifier.lightGlass(shape:Shape,tint:Color=Color.Transparent):Modifier{val level=LocalGlassLevel.current;val saver=LocalBatterySaver.current;val strength=when(level){GlassLevel.LOW->.72f;GlassLevel.HIGH->1.28f;else->1f};return this.clip(shape).background(Color.White.copy(alpha=.025f)).glassBody(tint,if(saver).68f else strength).litRim(shape,tint,if(saver).46f else .70f*strength,1.dp)}
@Composable fun Modifier.floatingGlass(shape:Shape,tint:Color=Color.Transparent,elevation:Dp=18.dp):Modifier{val level=LocalGlassLevel.current;val saver=LocalBatterySaver.current;val strength=when(level){GlassLevel.LOW->1.05f;GlassLevel.HIGH->1.8f;else->1.55f};val base=if(saver)this else this.shadow(elevation,shape,ambientColor=tint.copy(alpha=.28f),spotColor=tint.copy(alpha=.48f));return base.clip(shape).background(Color(0xFF141027).copy(alpha=.86f)).glassBody(tint,if(saver).78f else strength).litRim(shape,tint,if(saver).55f else .92f,1.2.dp)}
private fun Modifier.glassBody(tint:Color,strength:Float)=drawWithCache{val body=Brush.verticalGradient(arrayOf(0f to Color.White.copy(alpha=(.18f*strength).coerceAtMost(.30f)),.34f to tint.copy(alpha=(.10f*strength).coerceAtMost(.18f)),.76f to tint.copy(alpha=(.055f*strength).coerceAtMost(.12f)),1f to Color.White.copy(alpha=.025f)));val sheen=Brush.radialGradient(listOf(Color.White.copy(alpha=(.24f*strength).coerceAtMost(.34f)),Color.White.copy(alpha=.06f),Color.Transparent),Offset(size.width*.22f,0f),(size.width*.78f).coerceAtLeast(1f));val side=Brush.linearGradient(listOf(Color.White.copy(alpha=.09f),Color.Transparent,tint.copy(alpha=.08f)),Offset.Zero,Offset(size.width,size.height));onDrawBehind{drawRect(body);drawRect(sheen,size=size.copy(height=size.height*.58f));drawRect(side)}}
private fun Modifier.litRim(shape:Shape,tint:Color,alpha:Float,width:Dp)=border(width,Brush.linearGradient(arrayOf(0f to Color.White.copy(alpha=alpha),.23f to Color.White.copy(alpha=alpha*.5f),.58f to tint.copy(alpha=alpha*.25f),1f to Color.White.copy(alpha=alpha*.09f)),Offset.Zero,Offset(1000f,1000f)),shape)
@Composable fun LiquidGlassSurface(modifier:Modifier=Modifier,shape:Shape,tint:Color=Color.Transparent,elevation:Dp=0.dp,content:@Composable BoxScope.()->Unit){Box(modifier.liquidGlass(shape,tint,elevation),content=content)}
