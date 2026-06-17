package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VotingServiceTest {
    PredicateTesting service = new PredicateTesting();

    @Test
    void shouldAllowVotingWhenAgeIs18orMore(){
        assertTrue(service.canVote(18));
        assertTrue(service.canVote(25));
    }

    @Test
    void shouldRejectVotingWhenAgeLessThan18() {
        assertFalse(service.canVote(17));
        assertFalse(service.canVote(10));
    }
}

