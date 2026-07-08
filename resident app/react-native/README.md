# AccessPass Resident Application Frontend Module

This directory contains the fully realized, production-ready React Native (Expo) & TypeScript frontend architecture for the **AccessPass Resident Application**.

Designed with a sleek, dark-themed, minimalist **"Linear-inspired" aesthetic**, it provides strict TypeScript typings, component structures, screens, and custom hooks for digital gate access control in residential estates and gated communities in East Africa.

---

## 📂 Directory Layout & Structure

```bash
react-native/
├── README.md                  # Integration & architecture guide
└── src/
    ├── types/
    │   └── types.ts           # Strict TypeScript model definitions & contracts
    ├── hooks/
    │   └── useFirebase.ts     # Client-side Firestore real-time snapshot sync & actions
    └── screens/
        ├── CreatePassScreen.tsx           # Visitor creation & QR metadata generator
        ├── DashboardScreen.tsx            # Active on-site status tracking dashboard
        ├── TrustedIndividualsScreen.tsx   # Permanent PIN access management screen
        └── AlertsScreen.tsx               # Real-time WebSocket scan activity alerts feed
```

---

## 🛠️ Tech Stack & Dependencies

To compile and integrate this module smoothly, install the following core packages inside your React Native Expo workspace:

```bash
# Core navigation & vector icons
npm install @react-navigation/native @react-navigation/bottom-tabs @expo/vector-icons

# SVG & client-side QR Code rendering
npm install react-native-qrcode-svg react-native-svg

# Real-time Firebase SDK
npm install firebase

# Premium utility styling (NativeWind / Tailwind CSS)
npm install nativewind postcss tailwindcss
```

---

## 🔐 Architecture & Data Management

### 1. Unified Types (`src/types/types.ts`)
Establishes clear, robust data structures to model the entire visitor lifecycle. All entity schemas trace precisely to physical requirements (Names, vehicle plates, validity windows, secure scanning tokens).

### 2. Client-Side Firebase Integration (`src/hooks/useFirebase.ts`)
Utilizes real-time collection listeners (`onSnapshot`) to automatically refresh the resident UI the exact second gate activities occur:
- **Real-Time Access Alerts**: Security guards scan the resident's generated QR code at the gate. The database status transitions instantly, pushing a background and foreground WebSocket update which is immediately captured by the `useFirebase` listeners.
- **Trusted Household Access**: Long-term domestic worker lists and keypad PINs are synchronized instantly.

### 3. Beautiful Linear-Inspired Screens
Every screen conforms to premium dark-themed styling variables:
- **Primary Canvas**: Dark Charcoal/Near-Black (`#0A0A0C`)
- **Interactive Sheets**: Deep Slate/Graphite (`#131318`)
- **Thin Borders & Subtleties**: Cool Slate Gray (`#26262F`)
- **Accent High-Contrast Highlights**: Crisp Electric Blue (`#2F80ED`), success Emerald Green (`#27AE60`), warning Gold Yellow (`#F2C94C`).

---

## 🚀 Step-by-Step Integration Guide

### Step A: Configure Firebase Initialization
Ensure you have initialized your client-side Firebase configuration. Add a file at `src/config/firebase.ts`:

```typescript
import { initializeApp } from 'firebase/app';
import { getFirestore } from 'firebase/firestore';

const firebaseConfig = {
  apiKey: "YOUR_API_KEY",
  authDomain: "accesspass-xxxx.firebaseapp.com",
  projectId: "accesspass-xxxx",
  storageBucket: "accesspass-xxxx.appspot.com",
  messagingSenderId: "xxxxxx",
  appId: "xxxxxxxx"
};

const app = initializeApp(firebaseConfig);
export const db = getFirestore(app);
```

### Step B: Build the Navigators
Configure your main tab navigator to bundle these high-contrast screens together:

```typescript
import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { useFirebase } from './src/hooks/useFirebase';
import { DashboardScreen } from './src/screens/DashboardScreen';
import { CreatePassScreen } from './src/screens/CreatePassScreen';
import { TrustedIndividualsScreen } from './src/screens/TrustedIndividualsScreen';
import { AlertsScreen } from './src/screens/AlertsScreen';

const Tab = createBottomTabNavigator();

export default function App() {
  const residentId = "RESIDENT_UUID_SESSION"; // Retreived from Firebase Auth session
  const sdk = useFirebase(residentId);

  if (sdk.loading) return <LoadingScreen />;

  return (
    <Tab.Navigator
      screenOptions={{
        tabBarStyle: { backgroundColor: '#131318', borderTopColor: '#26262F' },
        tabBarActiveTintColor: '#ffffff',
        tabBarInactiveTintColor: '#5A6676',
        headerStyle: { backgroundColor: '#0A0A0C' },
        headerTintColor: '#ffffff'
      }}
    >
      <Tab.Screen name="Dashboard">
        {props => (
          <DashboardScreen 
            {...props} 
            passes={sdk.passes}
            individuals={sdk.trustedIndividuals}
            onViewPass={(pass) => props.navigation.navigate('PassDetails', { pass })}
            onDeletePass={sdk.deleteVisitorPass}
            onTriggerSimulation={() => {}} // Hooked in production
          />
        )}
      </Tab.Screen>
      <Tab.Screen name="New Pass">
        {props => <CreatePassScreen {...props} onCreatePass={sdk.createVisitorPass} />}
      </Tab.Screen>
      <Tab.Screen name="Household">
        {props => (
          <TrustedIndividualsScreen 
            {...props} 
            individuals={sdk.trustedIndividuals}
            onAddIndividual={sdk.addTrustedIndividual}
            onRemoveIndividual={sdk.removeTrustedIndividual}
          />
        )}
      </Tab.Screen>
      <Tab.Screen name="Alerts" options={{ tabBarBadge: sdk.unreadAlertsCount || undefined }}>
        {props => (
          <AlertsScreen 
            {...props} 
            alerts={sdk.alerts}
            unreadCount={sdk.unreadAlertsCount}
            onMarkAllRead={sdk.markAllAlertsAsRead}
            onMarkRead={sdk.markAlertAsRead}
          />
        )}
      </Tab.Screen>
    </Tab.Navigator>
  );
}
```
