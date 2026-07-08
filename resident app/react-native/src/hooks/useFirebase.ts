import { useState, useEffect } from 'react';
import { db } from '../config/firebase'; // Assumed path to Firebase configuration initialize App
import { 
  collection, 
  onSnapshot, 
  addDoc, 
  deleteDoc, 
  doc, 
  updateDoc, 
  query, 
  orderBy, 
  where 
} from 'firebase/firestore';
import { VisitorPass, TrustedIndividual, GateAlert, FirebaseHookState } from '../types/types';

/**
 * Custom React Hook to sync and manage Firebase collections reactively 
 * for the AccessPass Resident Application.
 */
export const useFirebase = (residentId: string) => {
  const [state, setState] = useState<FirebaseHookState>({
    passes: [],
    trustedIndividuals: [],
    alerts: [],
    unreadAlertsCount: 0,
    loading: true,
    error: null,
  });

  useEffect(() => {
    if (!residentId) return;

    // Queries
    const passesQuery = query(
      collection(db, 'residents', residentId, 'visitor_passes'),
      orderBy('createdAt', 'desc')
    );

    const trustedQuery = query(
      collection(db, 'residents', residentId, 'trusted_individuals'),
      orderBy('name', 'asc')
    );

    const alertsQuery = query(
      collection(db, 'residents', residentId, 'gate_alerts'),
      orderBy('timestamp', 'desc')
    );

    // Subscribers
    const unsubPasses = onSnapshot(passesQuery, (snapshot) => {
      const passes: VisitorPass[] = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      } as VisitorPass));
      setState(prev => ({ ...prev, passes }));
    }, (error) => setState(prev => ({ ...prev, error: error.message })));

    const unsubTrusted = onSnapshot(trustedQuery, (snapshot) => {
      const trustedIndividuals: TrustedIndividual[] = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      } as TrustedIndividual));
      setState(prev => ({ ...prev, trustedIndividuals }));
    }, (error) => setState(prev => ({ ...prev, error: error.message })));

    const unsubAlerts = onSnapshot(alertsQuery, (snapshot) => {
      const alerts: GateAlert[] = snapshot.docs.map(doc => ({
        id: doc.id,
        ...doc.data()
      } as GateAlert));
      const unreadAlertsCount = alerts.filter(a => !a.isRead).length;
      setState(prev => ({ ...prev, alerts, unreadAlertsCount, loading: false }));
    }, (error) => setState(prev => ({ ...prev, error: error.message })));

    return () => {
      unsubPasses();
      unsubTrusted();
      unsubAlerts();
    };
  }, [residentId]);

  // Actions
  const createVisitorPass = async (passData: Omit<VisitorPass, 'id' | 'createdAt' | 'status' | 'passId'>) => {
    const id = Math.random().toString(36).substring(2, 11);
    const rawPassId = `ACSPSS-${passData.category.toUpperCase().replace(' ', '-')}-${id}`;
    const passId = rawPassId.substring(0, 32);
    
    const newPass: Omit<VisitorPass, 'id'> = {
      ...passData,
      passId: passId.toUpperCase(),
      status: 'Pending',
      createdAt: Date.now(),
    };

    const docRef = await addDoc(
      collection(db, 'residents', residentId, 'visitor_passes'),
      newPass
    );

    return { id: docRef.id, ...newPass } as VisitorPass;
  };

  const addTrustedIndividual = async (name: string, role: string, schedule: string) => {
    // Generate simple 6 digit access code PIN
    const code = Math.floor(100000 + Math.random() * 900000).toString();
    const newWorker = {
      name,
      role,
      schedule,
      passCode: code,
      status: 'Active',
      createdAt: Date.now()
    };

    await addDoc(
      collection(db, 'residents', residentId, 'trusted_individuals'),
      newWorker
    );
  };

  const removeTrustedIndividual = async (id: string) => {
    await deleteDoc(doc(db, 'residents', residentId, 'trusted_individuals', id));
  };

  const deleteVisitorPass = async (id: string) => {
    await deleteDoc(doc(db, 'residents', residentId, 'visitor_passes', id));
  };

  const markAlertAsRead = async (id: string) => {
    await updateDoc(
      doc(db, 'residents', residentId, 'gate_alerts', id),
      { isRead: true }
    );
  };

  const markAllAlertsAsRead = async () => {
    // In production, batch or individually update unread ones. Below is direct client-side helper outline
    const unread = state.alerts.filter(a => !a.isRead);
    await Promise.all(
      unread.map(alert => 
        updateDoc(doc(db, 'residents', residentId, 'gate_alerts', alert.id), { isRead: true })
      )
    );
  };

  return {
    ...state,
    createVisitorPass,
    addTrustedIndividual,
    removeTrustedIndividual,
    deleteVisitorPass,
    markAlertAsRead,
    markAllAlertsAsRead,
  };
};
