import { Link } from 'react-router-dom';
import { GuideOwl } from '../components/ui.jsx';
import { Logo } from '../components/Art.jsx';

export default function WelcomePage() {
  return (
    <main className="center-page welcome">
      <Logo as="h1" />
      <GuideOwl>Kumusta! Ako si Kuwago. Tara, maglaro tayo at matuto ng pangungusap!</GuideOwl>
      <div className="stack">
        <Link className="btn big primary" to="/create-account">Gumawa ng Account</Link>
        <Link className="btn big" to="/sign-in">Mag-sign In</Link>
      </div>
    </main>
  );
}
