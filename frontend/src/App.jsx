import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './auth/ProtectedRoute.jsx';
import { useAuth } from './auth/AuthContext.jsx';
import WelcomePage from './pages/WelcomePage.jsx';
import CreateAccountPage from './pages/CreateAccountPage.jsx';
import SignInPage from './pages/SignInPage.jsx';
import ForgotPasswordPage from './pages/ForgotPasswordPage.jsx';
import ResetPasswordPage from './pages/ResetPasswordPage.jsx';
import VerifyEmailPage from './pages/VerifyEmailPage.jsx';
import IslandMapPage from './pages/IslandMapPage.jsx';
import LevelPathPage from './pages/LevelPathPage.jsx';
import LevelIntroPage from './pages/LevelIntroPage.jsx';
import ResultsPage from './pages/ResultsPage.jsx';
import AvatarPage from './pages/AvatarPage.jsx';
import BadgesPage from './pages/BadgesPage.jsx';
import SettingsPage from './pages/SettingsPage.jsx';
import { Loading } from './components/ui.jsx';

// The game screen (with Phaser) loads only when needed, keeping the first load small.
const PlayPage = lazy(() => import('./pages/PlayPage.jsx'));

export default function App() {
  const { isSignedIn } = useAuth();
  return (
    <Routes>
      <Route path="/" element={isSignedIn ? <Navigate to="/map" replace /> : <WelcomePage />} />
      <Route path="/create-account" element={<CreateAccountPage />} />
      <Route path="/sign-in" element={<SignInPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/reset-password" element={<ResetPasswordPage />} />
      <Route path="/verify-email" element={<VerifyEmailPage />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/map" element={<IslandMapPage />} />
        <Route path="/islands/:islandId" element={<LevelPathPage />} />
        <Route path="/levels/:levelId/intro" element={<LevelIntroPage />} />
        <Route
          path="/levels/:levelId/play"
          element={<Suspense fallback={<Loading text="Inihahanda ang laro..." />}><PlayPage /></Suspense>}
        />
        <Route path="/results/:sessionId" element={<ResultsPage />} />
        <Route path="/avatar" element={<AvatarPage />} />
        <Route path="/badges" element={<BadgesPage />} />
        <Route path="/settings" element={<SettingsPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
