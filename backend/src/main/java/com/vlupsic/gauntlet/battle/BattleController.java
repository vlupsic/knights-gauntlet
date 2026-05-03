package com.vlupsic.gauntlet.battle;

import com.vlupsic.gauntlet.api.ApiTypes;
import com.vlupsic.gauntlet.domain.BattleEvent;
import com.vlupsic.gauntlet.domain.BattleState;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/battles")
public class BattleController {
    private final BattleService service;

    public BattleController(BattleService service) { this.service = service; }

    @PostMapping
    public ApiTypes.StartBattleResponse start(@Valid @RequestBody ApiTypes.StartBattleRequest req) {
        BattleState state = service.startBattle(req.encounterIndex(), req.hero());
        return new ApiTypes.StartBattleResponse(BattleMapper.toDto(state, List.of()));
    }

    @PostMapping("/{id}/player-move")
    public ApiTypes.PlayerMoveResponse playerMove(@PathVariable String id, @Valid @RequestBody ApiTypes.PlayerMoveRequest req) {
        int logSizeBefore = service.getState(id).log().size();
        BattleState state = service.playerMove(id, req.moveId());
        List<BattleEvent> recent = state.log().subList(logSizeBefore, state.log().size());
        return new ApiTypes.PlayerMoveResponse(BattleMapper.toDto(state, recent));
    }

    @GetMapping("/{id}/next-move")
    public ApiTypes.NextMoveResponse nextMove(@PathVariable String id) {
        var resolution = service.nextMonsterMove(id);
        return new ApiTypes.NextMoveResponse(resolution.moveId(), BattleMapper.toDto(resolution.state(), resolution.events()));
    }

    @PostMapping("/{id}/end")
    public ApiTypes.EndBattleResponse end(@PathVariable String id) {
        return service.endBattle(id);
    }
}
