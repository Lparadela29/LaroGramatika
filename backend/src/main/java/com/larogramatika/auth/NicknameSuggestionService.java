package com.larogramatika.auth;

import com.larogramatika.repository.LearnerRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Checks nickname availability and suggests alternatives (e.g., Ana7, AnaBituin). */
@Service
public class NicknameSuggestionService {

    private static final List<String> WORDS = List.of("Bituin", "Araw", "Ulap", "Dagat", "Bulak", "Ilog");

    private final LearnerRepository learnerRepository;

    public NicknameSuggestionService(LearnerRepository learnerRepository) {
        this.learnerRepository = learnerRepository;
    }

    public boolean isAvailable(String nickname) {
        return !learnerRepository.existsByNicknameIgnoreCase(nickname);
    }

    public List<String> suggest(String nickname) {
        List<String> suggestions = new ArrayList<>();
        String base = nickname.replaceAll("[^A-Za-z0-9]", "");
        if (base.isEmpty()) {
            base = "Bata";
        }
        int guard = 0;
        while (suggestions.size() < 3 && guard++ < 40) {
            String candidate = guard % 2 == 0
                    ? trim(base, 13) + ThreadLocalRandom.current().nextInt(1, 100)
                    : trim(base, 15 - 6) + WORDS.get(ThreadLocalRandom.current().nextInt(WORDS.size()));
            candidate = trim(candidate, 15);
            if (candidate.length() >= 3 && !suggestions.contains(candidate) && isAvailable(candidate)) {
                suggestions.add(candidate);
            }
        }
        return suggestions;
    }

    private static String trim(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }
}
