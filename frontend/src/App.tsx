import { useGameStore } from './store/gameStore';
import { MainMenu } from './scenes/MainMenu';
import { RunMap } from './scenes/RunMap';
import { Battle } from './scenes/Battle';
import { PostBattle } from './scenes/PostBattle';
import { MoveManagement } from './scenes/MoveManagement';

export default function App() {
  const scene = useGameStore(s => s.scene);
  const showMoveManagement = useGameStore(s => s.showMoveManagement);
  return (
    <div className="h-full">
      {scene === 'menu' && <MainMenu />}
      {scene === 'map' && <RunMap />}
      {scene === 'battle' && <Battle />}
      {scene === 'postBattle' && <PostBattle />}
      {showMoveManagement && <MoveManagement />}
    </div>
  );
}
