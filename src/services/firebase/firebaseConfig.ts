import { initializeApp, getApps, getApp, FirebaseApp } from 'firebase/app';
import { getAuth, Auth } from 'firebase/auth';
import { getFirestore, Firestore } from 'firebase/firestore';
import appletConfig from '../../../firebase-applet-config.json';

const apiKey =
  import.meta.env.VITE_FIREBASE_API_KEY ||
  appletConfig?.apiKey ||
  'AIzaSyDo-YjVw66QDyt-aHg6soGlTgMfkao-YX8';

const projectId =
  import.meta.env.VITE_FIREBASE_PROJECT_ID ||
  appletConfig?.projectId ||
  'the-seeker-xt8c4';

const authDomain =
  import.meta.env.VITE_FIREBASE_AUTH_DOMAIN ||
  appletConfig?.authDomain ||
  `${projectId}.firebaseapp.com`;

const storageBucket =
  import.meta.env.VITE_FIREBASE_STORAGE_BUCKET ||
  appletConfig?.storageBucket ||
  `${projectId}.firebasestorage.app`;

const messagingSenderId =
  import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID ||
  appletConfig?.messagingSenderId ||
  '63631612601';

const appId =
  import.meta.env.VITE_FIREBASE_APP_ID ||
  appletConfig?.appId ||
  '1:63631612601:web:63aec97000b4f04cc69968';

const databaseId =
  import.meta.env.VITE_FIRESTORE_DATABASE_ID ||
  appletConfig?.firestoreDatabaseId ||
  'ai-studio-miyawa-f1fc4dab-8975-4e5c-8808-58cc48f3dae9';

const firebaseConfig = {
  apiKey,
  authDomain,
  projectId,
  storageBucket,
  messagingSenderId,
  appId,
};

let app: FirebaseApp;
try {
  app = getApps().length === 0 ? initializeApp(firebaseConfig) : getApp();
} catch (error) {
  console.error('Failed to initialize Firebase App:', error);
  app = getApps().length > 0 ? getApp() : initializeApp(firebaseConfig);
}

export const auth: Auth = getAuth(app);

// Initialize Firestore with custom database ID if provisioned
let firestoreInstance: Firestore;
try {
  firestoreInstance = databaseId ? getFirestore(app, databaseId) : getFirestore(app);
} catch (e) {
  console.warn('Initializing default Firestore instance:', e);
  firestoreInstance = getFirestore(app);
}

export const db: Firestore = firestoreInstance;
export const isFirebaseConfigured = true;
export { app };
export default app;
