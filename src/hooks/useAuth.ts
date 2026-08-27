import { useState, useEffect } from 'react';
import { AuthService } from '../services/auth/authService';
import { UserAccount } from '../types';

export function useAuth() {
  const authService = AuthService.getInstance();
  const [user, setUser] = useState<UserAccount | null>(authService.getCurrentUser());
  const [isLocked, setIsLocked] = useState<boolean>(authService.isSessionLocked());
  const [isLoading, setIsLoading] = useState<boolean>(!authService.isInitialized());

  useEffect(() => {
    const unsubscribe = authService.subscribe((updatedUser, locked) => {
      setUser(updatedUser);
      setIsLocked(locked);
      setIsLoading(false);
    });
    return unsubscribe;
  }, []);

  return {
    user,
    isLocked,
    isLoading,
    login: (email: string, pass: string) => authService.login(email, pass),
    signUp: (email: string, pass: string, name?: string) => authService.signUp(email, pass, name),
    unlockSession: (pass: string) => authService.unlockSession(pass),
    sendPasswordReset: (email: string) => authService.sendPasswordReset(email),
    logout: () => authService.logout(),
  };
}
