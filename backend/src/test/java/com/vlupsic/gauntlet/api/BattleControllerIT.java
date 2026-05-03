package com.vlupsic.gauntlet.api;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class BattleControllerIT {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void runConfigReturnsHeroAndFiveEncounters() throws Exception {
        mvc.perform(get("/api/run/config"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.hero.id", is("knight")))
           .andExpect(jsonPath("$.encounters.length()", is(5)))
           .andExpect(jsonPath("$.moves.length()", greaterThanOrEqualTo(24)));
    }

    @Test
    void startBattle_thenPlayMove_thenGetMonsterMove() throws Exception {
        String startBody = """
            { "encounterIndex": 0,
              "hero": { "id": "knight", "level": 1,
                "stats": { "health": 50, "attack": 10, "defense": 8, "magic": 8 },
                "equippedMoveIds": ["slash","shield_up","battle_cry","second_wind"] } }
            """;
        MvcResult started = mvc.perform(post("/api/battles").contentType(MediaType.APPLICATION_JSON).content(startBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.state.phase", is("HERO_TURN")))
            .andReturn();
        String battleId = json.readTree(started.getResponse().getContentAsString()).get("state").get("battleId").asText();

        mvc.perform(post("/api/battles/" + battleId + "/player-move")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"moveId\":\"slash\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.state.phase", anyOf(is("MONSTER_TURN"), is("FINISHED"))));

        mvc.perform(get("/api/battles/" + battleId + "/next-move"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.moveId", notNullValue()));
    }

    @Test
    void unknownBattleId_returns404() throws Exception {
        mvc.perform(get("/api/battles/does-not-exist/next-move"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code", is("BATTLE_NOT_FOUND")));
    }

    @Test
    void invalidMoveId_returns400() throws Exception {
        String startBody = """
            { "encounterIndex": 0,
              "hero": { "id": "knight", "level": 1,
                "stats": { "health": 50, "attack": 10, "defense": 8, "magic": 8 },
                "equippedMoveIds": ["slash","shield_up","battle_cry","second_wind"] } }
            """;
        MvcResult started = mvc.perform(post("/api/battles").contentType(MediaType.APPLICATION_JSON).content(startBody))
            .andReturn();
        String battleId = json.readTree(started.getResponse().getContentAsString()).get("state").get("battleId").asText();

        mvc.perform(post("/api/battles/" + battleId + "/player-move")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"moveId\":\"shadow_bolt\"}"))    // not equipped
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code", is("INVALID_MOVE")));
    }

    @Test
    void nextMoveIsIdempotentWithinATurn() throws Exception {
        String battleId = startStandardBattle();
        mvc.perform(post("/api/battles/" + battleId + "/player-move")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"moveId\":\"slash\"}"))
            .andExpect(status().isOk());

        MvcResult first = mvc.perform(get("/api/battles/" + battleId + "/next-move"))
            .andExpect(status().isOk()).andReturn();
        MvcResult second = mvc.perform(get("/api/battles/" + battleId + "/next-move"))
            .andExpect(status().isOk()).andReturn();

        String firstMove = json.readTree(first.getResponse().getContentAsString()).get("moveId").asText();
        String secondMove = json.readTree(second.getResponse().getContentAsString()).get("moveId").asText();
        org.assertj.core.api.Assertions.assertThat(firstMove).isEqualTo(secondMove);
    }

    @Test
    void invalidatedRequest_returns400_validationFailed() throws Exception {
        // empty equippedMoveIds violates @Size(min=1) — reaches the @Valid cascade
        String startBody = """
            { "encounterIndex": 0,
              "hero": { "id": "knight", "level": 1,
                "stats": { "health": 50, "attack": 10, "defense": 8, "magic": 8 },
                "equippedMoveIds": [] } }
            """;
        mvc.perform(post("/api/battles").contentType(MediaType.APPLICATION_JSON).content(startBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code", is("VALIDATION_FAILED")));
    }

    @Test
    void endBattleBeforeFinished_returns400() throws Exception {
        String battleId = startStandardBattle();
        mvc.perform(post("/api/battles/" + battleId + "/end"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code", is("INVALID_MOVE")));
    }

    private String startStandardBattle() throws Exception {
        String startBody = """
            { "encounterIndex": 0,
              "hero": { "id": "knight", "level": 1,
                "stats": { "health": 50, "attack": 10, "defense": 8, "magic": 8 },
                "equippedMoveIds": ["slash","shield_up","battle_cry","second_wind"] } }
            """;
        MvcResult started = mvc.perform(post("/api/battles").contentType(MediaType.APPLICATION_JSON).content(startBody))
            .andExpect(status().isOk()).andReturn();
        return json.readTree(started.getResponse().getContentAsString()).get("state").get("battleId").asText();
    }
}
