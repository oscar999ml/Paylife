package com.example.pastelpaylife1.service

data class WalletConfig(
    val code: String,
    val displayName: String,
    val packageNames: List<String>,
    val prefKey: String,
    val defaultCurrency: String = "BOB",
    val legacyPrefKeys: List<String> = emptyList(),
) {
    val packageName: String get() = packageNames.first()
}

object SupportedWallets {
    val ALL: List<WalletConfig> = listOf(
        // Bolivia (BOB)
        WalletConfig(
            code = "YAPE_BO",
            displayName = "Yape Bolivia",
            packageNames = listOf("com.bcp.bo.wallet", "com.bcp.bo.yape"),
            prefKey = "wallet_YAPE_BO",
            defaultCurrency = "BOB"
        ),
        WalletConfig(
            code = "ALTOKE_SOL",
            displayName = "Altoke (BancoSol)",
            packageNames = listOf("com.bancosol.altoke"),
            prefKey = "wallet_ALTOKE_SOL",
            defaultCurrency = "BOB",
            legacyPrefKeys = listOf("wallet_ALTOKE")
        ),
        WalletConfig(
            code = "BNB_MOVIL",
            displayName = "BNB Móvil (BNB)",
            packageNames = listOf("bnb.com.bo.bnbmovil", "bo.com.bnb.mbanking"),
            prefKey = "wallet_BNB",
            defaultCurrency = "BOB"
        ),
        WalletConfig(
            code = "BCP_BO",
            displayName = "BCP Bolivia (Banca Móvil)",
            packageNames = listOf("com.mooveit.bcpb"),
            prefKey = "wallet_BCP",
            defaultCurrency = "BOB"
        ),
        WalletConfig(
            code = "UNION_UNIMOVIL",
            displayName = "Banco Unión (UNImóvil Plus)",
            packageNames = listOf("com.bancounion.unimovilplus"),
            prefKey = "wallet_UNION_UNIMOVIL",
            defaultCurrency = "BOB",
            legacyPrefKeys = listOf("wallet_UNION_ZAS") // antiguo toggle mezclado UNInet+/ZAS
        ),
        WalletConfig(
            code = "YASTA",
            displayName = "Yasta (Banco Unión)",
            packageNames = listOf("com.busa.wallet"),
            prefKey = "wallet_YASTA",
            defaultCurrency = "BOB"
        ),
        WalletConfig(
            code = "ZAS_ECO",
            displayName = "ZAS (Banco Económico)",
            packageNames = listOf("bec.vdb.direct"),
            prefKey = "wallet_ZAS_ECO",
            defaultCurrency = "BOB"
        ),
        WalletConfig(
            code = "TIGO_MONEY",
            displayName = "Tigo Money Bolivia",
            packageNames = listOf("bo.tigo.mfsapp"),
            prefKey = "wallet_TIGO_MONEY",
            defaultCurrency = "BOB"
        ),
        WalletConfig(
            code = "MERCADOPAGO",
            displayName = "Mercado Pago",
            packageNames = listOf("com.mercadopago.wallet"),
            prefKey = "wallet_MERCADOPAGO",
            defaultCurrency = "BOB"
        ),

        // Internacional
        WalletConfig(
            code = "YAPE_PE",
            displayName = "Yape Perú",
            packageNames = listOf("com.bcp.innovacxion.yapeapp"),
            prefKey = "wallet_YAPE_PE",
            defaultCurrency = "PEN"
        ),
        WalletConfig(
            code = "TAKENOS",
            displayName = "Takenos",
            packageNames = listOf("com.takenos"),
            prefKey = "wallet_TAKENOS",
            defaultCurrency = "USD"
        ),
        WalletConfig(
            code = "MERU",
            displayName = "Meru",
            packageNames = listOf("com.getmeru.app"),
            prefKey = "wallet_MERU",
            defaultCurrency = "USD"
        ),
    )

    fun byPackage(packageName: String): WalletConfig? = ALL.find { packageName in it.packageNames }
}
