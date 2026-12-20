package com.emailapp.core.domain.usecase

import com.emailapp.core.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface BundleUseCases {
    // Query bundles
    suspend fun getBundles(accountIds: List<String>): Result<List<Bundle>>
    val bundlesFlow: Flow<List<Bundle>>

    // Messages in a bundle
    suspend fun getBundleMessages(
        bundleId: String,
        limit: Int,
        offset: Int
    ): Result<List<Message>>
    val bundleMessagesFlow: (String) -> Flow<List<Message>>

    // Bundle management
    suspend fun createCustomBundle(bundle: Bundle): Result<Bundle>
    suspend fun updateBundle(bundle: Bundle): Result<Bundle>
    suspend fun deleteBundle(bundleId: String): Result<Unit>

    // Rules
    suspend fun getBundleRules(bundleId: String): Result<List<BundleRule>>
    suspend fun addBundleRule(bundleId: String, rule: BundleRule): Result<BundleRule>
    suspend fun updateBundleRule(rule: BundleRule): Result<BundleRule>
    suspend fun deleteBundleRule(ruleId: String): Result<Unit>

    // Classification
    suspend fun classifyMessage(message: Message): BundleClassification
    suspend fun reclassifyAllMessages(): Result<Int>
}

// ===== Data Classes =====

data class Bundle(
    val id: String,
    val name: String,
    val displayName: String,
    val description: String,
    val iconRes: String,
    val color: Int, // ARGB
    val type: BundleType,
    val isSystem: Boolean,
    val isEnabled: Boolean,
    val accountIds: List<String>, // Empty = all accounts
    val folderIds: List<String>, // Empty = all folders
    val sortOrder: Int,
    val messageCount: Int,
    val unreadCount: Int
) {
    enum class BundleType {
        SYSTEM, // Built-in: Primary, Promotions, Social, Updates, Newsletters, Travel, Finance
        CUSTOM, // User-created
        SMART // ML-based (future)
    }

    companion object {
        // System bundle IDs
        const val PRIMARY_ID = "bundle_primary"
        const val PROMOTIONS_ID = "bundle_promotions"
        const val SOCIAL_ID = "bundle_social"
        const val UPDATES_ID = "bundle_updates"
        const val NEWSLETTERS_ID = "bundle_newsletters"
        const val TRAVEL_ID = "bundle_travel"
        const val FINANCE_ID = "bundle_finance"

        fun systemBundles(): List<Bundle> {
            val now = kotlinx.datetime.Instant.now()
            return listOf(
                Bundle(PRIMARY_ID, "primary", "Primary", "Personal conversations and important mail",
                    "ic_inbox", 0xFF2D6B4F, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 0, 0, 0),
                Bundle(PROMOTIONS_ID, "promotions", "Promotions", "Deals, offers, marketing emails",
                    "ic_local_offer", 0xFF6B5B2D, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 1, 0, 0),
                Bundle(SOCIAL_ID, "social", "Social", "Notifications from social networks",
                    "ic_share", 0xFF2D5B6B, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 2, 0, 0),
                Bundle(UPDATES_ID, "updates", "Updates", "Confirmations, receipts, bills, statements",
                    "ic_system_update", 0xFF5B2D6B, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 3, 0, 0),
                Bundle(NEWSLETTERS_ID, "newsletters", "Newsletters", "Subscriptions and periodic publications",
                    "ic_newspaper", 0xFF4A6B2D, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 4, 0, 0),
                Bundle(TRAVEL_ID, "travel", "Travel", "Flights, hotels, car rentals, itineraries",
                    "ic_flight", 0xFF6B4A2D, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 5, 0, 0),
                Bundle(FINANCE_ID, "finance", "Finance", "Banking, investments, payments, taxes",
                    "ic_account_balance", 0xFF2D6B5B, BundleType.SYSTEM, true, true, emptyList(), emptyList(), 6, 0, 0)
            )
        }
    }
}

data class BundleRule(
    val id: String,
    val bundleId: String,
    val condition: RuleCondition,
    val action: RuleAction,
    val priority: Int
)

sealed interface RuleCondition {
    data class FromContains(val patterns: List<String>) : RuleCondition
    data class SubjectContains(val patterns: List<String>) : RuleCondition
    data class HasHeader(val header: String, val valuePattern: String) : RuleCondition
    data class FromDomain(val domains: List<String>) : RuleCondition
    data class ListIdContains(val patterns: List<String>) : RuleCondition // For mailing lists
    data class SizeGreaterThan(val bytes: Long) : RuleCondition
    data class HasAttachment(val required: Boolean) : RuleCondition
}

sealed interface RuleAction {
    data class AddLabel(val label: String) : RuleAction
    data class RemoveLabel(val label: String) : RuleAction
    data class MoveToFolder(val folderId: String) : RuleAction
    data class MarkRead : RuleAction
    data class MarkFlagged : RuleAction
    data class AssignBundle(val bundleId: String) : RuleAction
}

data class BundleClassification(
    val bundleId: String,
    val confidence: Double, // 0.0 - 1.0
    val matchedRules: List<String> // Rule IDs
)

typealias Result = com.emailapp.core.domain.usecase.AccountUseCases.Result
typealias UseCaseError = com.emailapp.core.domain.usecase.AccountUseCases.UseCaseError
typealias Message = com.emailapp.core.domain.model.Message