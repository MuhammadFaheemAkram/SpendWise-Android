package co.bitfuse.spendwise.domain.model

enum class RecurrenceFrequency {
    WEEKLY,
    MONTHLY,
    // Phase 8B: the API also supports yearly rules (insurance, subscriptions).
    YEARLY,
}
