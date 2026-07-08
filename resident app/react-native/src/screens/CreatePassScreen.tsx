import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ScrollView,
  KeyboardAvoidingView,
  Platform,
  Alert,
} from 'react-native';
import { MaterialCommunityIcons } from '@expo/vector-icons';
import { VisitorPass, PassCategory } from '../types/types';

// Simple interface for Screen Props (e.g. Navigation)
interface CreatePassScreenProps {
  onCreatePass: (pass: Omit<VisitorPass, 'id' | 'createdAt' | 'status' | 'passId'>) => Promise<VisitorPass>;
  navigation: any;
}

export const CreatePassScreen: React.FC<CreatePassScreenProps> = ({ onCreatePass, navigation }) => {
  const [visitorName, setVisitorName] = useState('');
  const [vehicleRegistration, setVehicleRegistration] = useState('');
  const [category, setCategory] = useState<PassCategory>('Personal Visitor');
  const [validityHours, setValidityHours] = useState<number>(24);

  const categories: { name: PassCategory; icon: string; description: string }[] = [
    { name: 'Personal Visitor', icon: 'account', description: 'Friends and social visitors' },
    { name: 'Delivery Personnel', icon: 'truck-delivery', description: 'Couriers, food, and LPG delivery' },
    { name: 'Ride-Hailing Driver', icon: 'car', description: 'Uber, Bolt, or Little Cab pickups' },
    { name: 'Group Pass', icon: 'account-group', description: 'Multiple entries for private events' },
  ];

  const validityOptions = [
    { label: '2 hrs', hours: 2 },
    { label: '6 hrs', hours: 6 },
    { label: '24 hrs', hours: 24 },
    { label: '7 Days', hours: 168 },
  ];

  const handleSubmit = async () => {
    if (!visitorName.trim()) {
      Alert.alert('Error', 'Please enter a visitor name.');
      return;
    }

    try {
      const generatedPass = await onCreatePass({
        visitorName: visitorName.trim(),
        category,
        vehicleRegistration: vehicleRegistration.trim() || undefined,
        validityStart: Date.now(),
        validityEnd: Date.now() + validityHours * 60 * 60 * 1000,
      });

      Alert.alert(
        'Success',
        `Access pass generated for ${generatedPass.visitorName}!`,
        [
          {
            text: 'View Pass',
            onPress: () => navigation.navigate('PassDetails', { pass: generatedPass }),
          },
          { text: 'OK', onPress: () => navigation.navigate('Dashboard') },
        ]
      );

      // Reset Form State
      setVisitorName('');
      setVehicleRegistration('');
      setCategory('Personal Visitor');
      setValidityHours(24);
    } catch (error) {
      Alert.alert('Error', 'Failed to generate visitor pass. Please try again.');
    }
  };

  return (
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
      style={{ flex: 1 }}
      className="bg-[#0A0A0C]"
    >
      <ScrollView 
        contentContainerStyle={{ padding: 20, paddingBottom: 60 }} 
        showsVerticalScrollIndicator={false}
      >
        {/* Header Block */}
        <View className="mb-6">
          <Text className="text-[#2F80ED] text-[10px] font-black tracking-[1.5px] uppercase">
            Generate Visitor Pass
          </Text>
          <Text className="text-white text-2xl font-extrabold mt-1">
            New Access Token
          </Text>
          <Text className="text-[#8F9CAE] text-xs mt-1">
            Produce a dynamic scan key for secure estate entrance entry.
          </Text>
        </View>

        {/* Section 1: Identification */}
        <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-5 mb-5">
          <Text className="text-[#5A6676] text-[10px] font-bold tracking-[1px] uppercase mb-4">
            Visitor Identification
          </Text>

          {/* Visitor Name Input */}
          <View className="mb-4">
            <Text className="text-[#8F9CAE] text-xs font-semibold mb-2">Full Name / Service</Text>
            <TextInput
              value={visitorName}
              onChangeText={setVisitorName}
              placeholder="e.g. Kelvin Kimani"
              placeholderTextColor="#5A6676"
              className="bg-[#0A0A0C] border border-[#26262F] text-white rounded-xl px-4 py-3 text-sm focus:border-[#2F80ED]"
            />
          </View>

          {/* Vehicle Registration Input */}
          <View>
            <Text className="text-[#8F9CAE] text-xs font-semibold mb-2">Vehicle Registration (Optional)</Text>
            <TextInput
              value={vehicleRegistration}
              onChangeText={setVehicleRegistration}
              placeholder="e.g. KCD 456X"
              placeholderTextColor="#5A6676"
              autoCapitalize="characters"
              className="bg-[#0A0A0C] border border-[#26262F] text-white rounded-xl px-4 py-3 text-sm focus:border-[#2F80ED]"
            />
          </View>
        </View>

        {/* Section 2: Access Category */}
        <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-5 mb-5">
          <Text className="text-[#5A6676] text-[10px] font-bold tracking-[1px] uppercase mb-4">
            Access Category
          </Text>

          <View className="space-y-3">
            {categories.map((cat) => {
              const isSelected = category === cat.name;
              return (
                <TouchableOpacity
                  key={cat.name}
                  activeOpacity={0.7}
                  onPress={() => setCategory(cat.name)}
                  className={`flex-row items-center justify-between p-4 rounded-xl border ${
                    isSelected 
                      ? 'bg-[#2F80ED]/10 border-[#2F80ED]' 
                      : 'bg-transparent border-[#26262F]'
                  }`}
                >
                  <View className="flex-row items-center flex-1 pr-4">
                    <View className="bg-[#1E1E24] w-9 h-9 rounded-full items-center justify-center mr-3">
                      <MaterialCommunityIcons
                        name={cat.icon as any}
                        size={18}
                        color={isSelected ? '#2F80ED' : '#8F9CAE'}
                      />
                    </View>
                    <View className="flex-1">
                      <Text className={`text-sm font-semibold ${isSelected ? 'text-white' : 'text-[#8F9CAE]'}`}>
                        {cat.name}
                      </Text>
                      <Text className="text-[#5A6676] text-[10px] mt-0.5">
                        {cat.description}
                      </Text>
                    </View>
                  </View>
                  <View className={`w-4 h-4 rounded-full border items-center justify-center ${
                    isSelected ? 'border-[#2F80ED]' : 'border-[#5A6676]'
                  }`}>
                    {isSelected && <View className="w-2.5 h-2.5 rounded-full bg-[#2F80ED]" />}
                  </View>
                </TouchableOpacity>
              );
            })}
          </View>
        </View>

        {/* Section 3: Validity Window */}
        <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-5 mb-6">
          <Text className="text-[#5A6676] text-[10px] font-bold tracking-[1px] uppercase mb-4">
            Validity Duration Window
          </Text>

          <View className="flex-row justify-between gap-2">
            {validityOptions.map((opt) => {
              const isSelected = validityHours === opt.hours;
              return (
                <TouchableOpacity
                  key={opt.hours}
                  activeOpacity={0.7}
                  onPress={() => setValidityHours(opt.hours)}
                  className={`flex-1 py-3 items-center rounded-xl border ${
                    isSelected 
                      ? 'bg-[#2F80ED]/10 border-[#2F80ED]' 
                      : 'bg-[#0A0A0C] border-[#26262F]'
                  }`}
                >
                  <Text className={`text-xs font-bold ${isSelected ? 'text-white' : 'text-[#8F9CAE]'}`}>
                    {opt.label}
                  </Text>
                </TouchableOpacity>
              );
            })}
          </View>
        </View>

        {/* Submit Action Button */}
        <TouchableOpacity
          activeOpacity={0.8}
          onPress={handleSubmit}
          className="bg-[#2F80ED] h-14 rounded-2xl items-center justify-center flex-row shadow-lg shadow-[#2F80ED]/30"
        >
          <MaterialCommunityIcons name="qrcode" size={20} color="white" />
          <Text className="text-white font-extrabold text-base ml-2">
            Generate Access Pass & QR
          </Text>
        </TouchableOpacity>
      </ScrollView>
    </KeyboardAvoidingView>
  );
};
