import { useGameStore } from './store/gameStore';
import { MainMenu } from './scenes/MainMenu';
import { RunMap } from './scenes/RunMap';
import { Battle } from './scenes/Battle';
import { PostBattle } from './scenes/PostBattle';

export default function App() {
  const scene = useGameStore(s => s.scene);
  return (
    <div className="h-full">
      {scene === 'menu' && <MainMenu />}
      {scene === 'map' && <RunMap />}
      {scene === 'battle' && <Battle />}
      {scene === 'postBattle' && <PostBattle />}
    </div>
  );
}
