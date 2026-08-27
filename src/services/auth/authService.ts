import {
  createUserWithEmailAndPassword,
  signInWithEmailAndPassword,
  sendPasswordResetEmail,
  signOut,
  onAuthStateChanged,
  User as FirebaseUser,
  updateProfile,
} from 'firebase/auth';
import { doc, setDoc, getDoc, serverTimestamp } from 'firebase/firestore';
import { auth, db } from '../firebase/firebaseConfig';
import { UserAccount } from '../../types';
import { IndexedDbService } from '../database/indexedDb';
import { safeLocalStorage, safeSessionStorage } from '../../utils/safeStorage';

type AuthStateCallback = (user: UserAccount | null, isLocked: boolean) => void;

const STORAGE_KEY_CURRENT_USER = 'miyawa_user_account';
const EMAIL_REGEX = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

export class AuthService {
  private static instance: AuthService;
  private currentUser: UserAccount | null = null;
  private isLocked: boolean = false;
  private listeners: Set<AuthStateCallback> = new Set();
  private inactivityTimer: any = null;
  private isAuthInitialized: boolean = false;
  private readonly TIMEOUT_MS =
    (parseInt(import.meta.env.VITE_SESSION_TIMEOUT_MINUTES || '30', 10) || 30) * 60 * 1000;

  private constructor() {
    this.setupFirebaseListener();
    this.setupActivityListeners();
  }

  static getInstance(): AuthService {
    if (!AuthService.instance) {
      AuthService.instance = new AuthService();
    }
    return AuthService.instance;
  }

  /**
   * 3. Secure app routes using an onAuthStateChanged listener to verify
   * that only authenticated users can access main app screens.
   */
  private setupFirebaseListener() {
    try {
      onAuthStateChanged(auth, async (fbUser: FirebaseUser | null) => {
        this.isAuthInitialized = true;
        if (fbUser) {
          const userAccount: UserAccount = {
            uid: fbUser.uid,
            email: fbUser.email || '',
            displayName: fbUser.displayName || (fbUser.email ? fbUser.email.split('@')[0] : 'User'),
            createdAt: Date.now(),
            lastLoginAt: Date.now(),
          };

          // Fetch user record from Cloud Firestore
          try {
            const userDocRef = doc(db, 'users', fbUser.uid);
            const snap = await getDoc(userDocRef);
            if (snap.exists()) {
              const data = snap.data();
              if (data.displayName) {
                userAccount.displayName = data.displayName;
              }
            }
          } catch (e) {
            console.warn('Firestore user fetch note:', e);
          }

          this.currentUser = userAccount;
          this.persistUser(userAccount);
          this.resetInactivityTimer();
        } else {
          this.currentUser = null;
          this.isLocked = false;
          this.persistUser(null);
        }
        this.notifyListeners();
      });
    } catch (e) {
      this.isAuthInitialized = true;
      this.currentUser = null;
      this.notifyListeners();
    }
  }

  private persistUser(user: UserAccount | null) {
    if (user) {
      const serialized = JSON.stringify(user);
      safeLocalStorage.setItem(STORAGE_KEY_CURRENT_USER, serialized);
      safeSessionStorage.setItem(STORAGE_KEY_CURRENT_USER, serialized);
    } else {
      safeLocalStorage.removeItem(STORAGE_KEY_CURRENT_USER);
      safeSessionStorage.removeItem(STORAGE_KEY_CURRENT_USER);
    }
  }

  private setupActivityListeners() {
    const resetTimer = () => {
      if (this.currentUser && !this.isLocked) {
        this.resetInactivityTimer();
      }
    };

    if (typeof window !== 'undefined') {
      window.addEventListener('mousemove', resetTimer, { passive: true });
      window.addEventListener('keydown', resetTimer, { passive: true });
      window.addEventListener('touchstart', resetTimer, { passive: true });
      window.addEventListener('click', resetTimer, { passive: true });
    }
  }

  private resetInactivityTimer() {
    if (this.inactivityTimer) {
      clearTimeout(this.inactivityTimer);
    }
    this.inactivityTimer = setTimeout(() => {
      this.lockSessionDueToInactivity();
    }, this.TIMEOUT_MS);
  }

  private lockSessionDueToInactivity() {
    if (this.currentUser) {
      this.isLocked = true;
      this.notifyListeners();
    }
  }

  subscribe(callback: AuthStateCallback): () => void {
    this.listeners.add(callback);
    callback(this.currentUser, this.isLocked);
    return () => this.listeners.delete(callback);
  }

  private notifyListeners() {
    for (const l of this.listeners) {
      l(this.currentUser, this.isLocked);
    }
  }

  getCurrentUser(): UserAccount | null {
    return this.currentUser;
  }

  isSessionLocked(): boolean {
    return this.isLocked;
  }

  isInitialized(): boolean {
    return this.isAuthInitialized;
  }

  /**
   * Validate Email Format strictly
   */
  private validateEmail(email: string): string {
    const trimmed = (email || '').trim().toLowerCase();
    if (!trimmed) {
      throw new Error('Please enter your email address.');
    }
    if (!EMAIL_REGEX.test(trimmed)) {
      throw new Error('Invalid email address format. Please enter a valid email.');
    }
    return trimmed;
  }

  /**
   * Validate Password strictly
   */
  private validatePassword(password: string, isSignUp = false): string {
    if (!password || password.trim().length === 0) {
      throw new Error('Please enter your password.');
    }
    if (isSignUp && password.length < 6) {
      throw new Error('Password must be at least 6 characters long.');
    }
    return password;
  }

  /**
   * 4. User registration using createUserWithEmailAndPassword with minimum password
   * length validation (at least 6 characters) before writing user records to Cloud Firestore.
   */
  async signUp(email: string, password: string, displayName = 'User'): Promise<UserAccount> {
    const validEmail = this.validateEmail(email);
    const validPassword = this.validatePassword(password, true);
    const trimmedName = (displayName || '').trim() || validEmail.split('@')[0] || 'User';

    try {
      // 1. Create account with Firebase Authentication
      const cred = await createUserWithEmailAndPassword(auth, validEmail, validPassword);
      const fbUser = cred.user;

      if (trimmedName) {
        try {
          await updateProfile(fbUser, { displayName: trimmedName });
        } catch (pe) {
          console.warn('Profile update warning:', pe);
        }
      }

      // 2. Write User Record to Cloud Firestore
      const userDocRef = doc(db, 'users', fbUser.uid);
      await setDoc(
        userDocRef,
        {
          uid: fbUser.uid,
          email: validEmail,
          displayName: trimmedName,
          createdAt: serverTimestamp(),
          lastLoginAt: serverTimestamp(),
        },
        { merge: true }
      );

      const userAccount: UserAccount = {
        uid: fbUser.uid,
        email: validEmail,
        displayName: trimmedName,
        createdAt: Date.now(),
        lastLoginAt: Date.now(),
      };

      this.currentUser = userAccount;
      this.isLocked = false;
      this.persistUser(userAccount);
      this.resetInactivityTimer();
      this.notifyListeners();
      return userAccount;
    } catch (err: any) {
      console.error('Firebase SignUp failed:', err);
      throw new Error(this.mapAuthError(err, true));
    }
  }

  /**
   * 1. Replace any mock or dummy login logic. Use Firebase signInWithEmailAndPassword
   * to authenticate users with valid credentials only. Block logins with arbitrary passwords.
   */
  async login(email: string, password: string): Promise<UserAccount> {
    const validEmail = this.validateEmail(email);
    const validPassword = this.validatePassword(password, false);

    try {
      const cred = await signInWithEmailAndPassword(auth, validEmail, validPassword);
      const fbUser = cred.user;

      const userAccount: UserAccount = {
        uid: fbUser.uid,
        email: fbUser.email || validEmail,
        displayName: fbUser.displayName || (fbUser.email ? fbUser.email.split('@')[0] : 'User'),
        createdAt: Date.now(),
        lastLoginAt: Date.now(),
      };

      // Sync last login to Cloud Firestore
      try {
        const userDocRef = doc(db, 'users', fbUser.uid);
        const snap = await getDoc(userDocRef);
        if (snap.exists()) {
          const data = snap.data();
          if (data.displayName) {
            userAccount.displayName = data.displayName;
          }
        }
        await setDoc(
          userDocRef,
          {
            lastLoginAt: serverTimestamp(),
          },
          { merge: true }
        );
      } catch (firestoreError) {
        console.warn('Firestore login update note:', firestoreError);
      }

      this.currentUser = userAccount;
      this.isLocked = false;
      this.persistUser(userAccount);
      this.resetInactivityTimer();
      this.notifyListeners();
      return userAccount;
    } catch (err: any) {
      console.error('Firebase Login failed:', err);
      throw new Error(this.mapAuthError(err, false));
    }
  }

  /**
   * Re-authenticate and unlock session with Firebase credentials
   */
  async unlockSession(password: string): Promise<boolean> {
    if (!this.currentUser) {
      throw new Error('No active user session to unlock.');
    }
    const validPassword = this.validatePassword(password, false);

    try {
      await signInWithEmailAndPassword(auth, this.currentUser.email, validPassword);
      this.isLocked = false;
      this.resetInactivityTimer();
      this.notifyListeners();
      return true;
    } catch (err: any) {
      console.error('Session unlock failed:', err);
      throw new Error(this.mapAuthError(err, false));
    }
  }

  /**
   * Send Password Reset Email via Firebase
   */
  async sendPasswordReset(email: string): Promise<void> {
    const validEmail = this.validateEmail(email);
    try {
      await sendPasswordResetEmail(auth, validEmail);
    } catch (err: any) {
      console.error('Password reset failed:', err);
      throw new Error(this.mapAuthError(err, false));
    }
  }

  /**
   * Sign Out current user
   */
  async logout(): Promise<void> {
    if (this.currentUser) {
      try {
        await IndexedDbService.clearUserData(this.currentUser.uid);
      } catch (e) {
        console.warn('IndexedDB cleanup note:', e);
      }
    }

    try {
      await signOut(auth);
    } catch (e) {
      console.warn('Firebase signout note:', e);
    }

    this.persistUser(null);
    this.currentUser = null;
    this.isLocked = false;
    if (this.inactivityTimer) {
      clearTimeout(this.inactivityTimer);
      this.inactivityTimer = null;
    }
    this.notifyListeners();
  }

  /**
   * 2. Handle authentication errors cleanly:
   * Catches auth/user-not-found, auth/wrong-password, auth/invalid-email, etc.
   * Displays clear error messages on the UI and prevents navigation to the app home screen.
   */
  private mapAuthError(err: any, isSignUp: boolean): string {
    const code = err?.code || '';
    const message = err?.message || '';

    switch (code) {
      case 'auth/user-not-found':
        return 'No account found with this email address. Please check your email or create an account.';
      case 'auth/wrong-password':
        return 'Incorrect password. Please verify your password and try again.';
      case 'auth/invalid-credential':
        return isSignUp
          ? 'Invalid credentials provided. Please verify the email format and password.'
          : 'Invalid email or password. Please verify your credentials and try again.';
      case 'auth/invalid-email':
        return 'The email address format is invalid. Please enter a valid email address.';
      case 'auth/email-already-in-use':
        return 'An account with this email already exists. Please sign in instead.';
      case 'auth/weak-password':
        return 'Password is too weak. Please use at least 6 characters.';
      case 'auth/too-many-requests':
        return 'Too many failed attempts. Access to this account has been temporarily blocked for security. Please try again later or reset your password.';
      case 'auth/network-request-failed':
        return 'Network connection failed. Please check your internet connection and try again.';
      case 'auth/user-disabled':
        return 'This account has been disabled. Please contact support.';
      case 'auth/operation-not-allowed':
        return 'Email/Password sign-in method is not enabled in the Firebase Console. Please enable Email/Password under Authentication > Sign-in method.';
      case 'auth/api-key-not-valid':
      case 'auth/invalid-api-key':
        return 'Firebase API key is invalid. Please verify your Firebase project configuration.';
      case 'auth/requires-recent-login':
        return 'This sensitive action requires recent authentication. Please sign in again.';
      default:
        if (message.includes('Password should be at least 6 characters')) {
          return 'Password must be at least 6 characters long.';
        }
        return message || 'Authentication failed. Please verify your credentials and try again.';
    }
  }
}
