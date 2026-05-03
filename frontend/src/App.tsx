import { useGameStore } from './store/gameStore';
import { MainMenu } from './scenes/MainMenu';
import { RunMap } from './scenes/RunMap';

export default function App() {
  const scene = useGameStore(s => s.scene);
  return (
    <div className="h-full">
      {scene === 'menu' && <MainMenu />}
      {scene === 'map' && <RunMap />}
      {/* battle, postBattle, moveManagement wired in later phases */}
    </div>
  );
}
