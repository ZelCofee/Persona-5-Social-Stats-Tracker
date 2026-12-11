package com.p5.socialstats

import android.content.Context

/**
 * Busca recursos pelo NOME. Assim o código não depende do pacote da classe R
 * (que muda conforme o "namespace" do seu projeto) e não precisa de "import ...R".
 */
object Res {
    fun id(ctx: Context, name: String): Int = ctx.resources.getIdentifier(name, "id", ctx.packageName)
    fun layout(ctx: Context, name: String): Int = ctx.resources.getIdentifier(name, "layout", ctx.packageName)
    fun drawable(ctx: Context, name: String): Int = ctx.resources.getIdentifier(name, "drawable", ctx.packageName)
}
