package com.example.vocabulary.review.application;

public record ReviewStats(long totalVocabulary, long dueNow, long newCount, long learningCount, long reviewingCount,
                          long masteredCount, long reviewedToday, long againToday, long hardToday, long goodToday,
                          long easyToday, long correctToday, long incorrectToday) { }
