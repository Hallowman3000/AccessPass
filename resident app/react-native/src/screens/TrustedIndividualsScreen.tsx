import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ScrollView,
  FlatList,
  Alert,
} from 'react-native';
import { MaterialCommunityIcons } from '@expo/vector-icons';
import { TrustedIndividual } from '../types/types';

interface TrustedIndividualsScreenProps {
  individuals: TrustedIndividual[];
  onAddIndividual: (name: string, role: string, schedule: string) => Promise<void>;
  onRemoveIndividual: (id: string, name: string) => Promise<void>;
}

export const TrustedIndividualsScreen: React.FC<TrustedIndividualsScreenProps> = ({
  individuals,
  onAddIndividual,
  onRemoveIndividual,
}) => {
  const [name, setName] = useState('');
  const [role, setRole] = useState<'Domestic Worker' | 'Gardener' | 'Family Member' | 'Other Driver'>('Domestic Worker');
  const [schedule, setSchedule] = useState('Daily');

  const roles: ('Domestic Worker' | 'Gardener' | 'Family Member' | 'Other Driver')[] = [
    'Domestic Worker',
    'Gardener',
    'Family Member',
    'Other Driver',
  ];

  const schedules = ['Daily', 'Mon, Wed, Fri', 'Tue, Thu', 'Weekends'];

  const handleRegister = async () => {
    if (!name.trim()) {
      Alert.alert('Error', 'Please enter a name.');
      return;
    }

    try {
      await onAddIndividual(name.trim(), role, schedule);
      Alert.alert('Success', `${name.trim()} successfully registered!`);
      setName('');
      setRole('Domestic Worker');
      setSchedule('Daily');
    } catch (e) {
      Alert.alert('Error', 'Failed to register. Please try again.');
    }
  };

  const handleRevoke = (item: TrustedIndividual) => {
    Alert.alert(
      'Revoke Access',
      `Are you sure you want to revoke long-term gate access for ${item.name}? This will instantly deactivate their passcode PIN.`,
      [
        { text: 'Cancel', style: 'cancel' },
        { 
          text: 'Revoke', 
          style: 'destructive',
          onPress: () => onRemoveIndividual(item.id, item.name)
        }
      ]
    );
  };

  const getRoleIcon = (userRole: string) => {
    switch (userRole) {
      case 'Domestic Worker': return 'broom';
      case 'Gardener': return 'flower';
      case 'Family Member': return 'account-heart';
      default: return 'card-account-details-outline';
    }
  };

  return (
    <View className="flex-1 bg-[#0A0A0C]">
      <FlatList
        data={individuals}
        keyExtractor={(item) => item.id}
        contentContainerStyle={{ padding: 20, paddingBottom: 100 }}
        showsVerticalScrollIndicator={false}
        ListHeaderComponent={
          <View className="mb-6">
            {/* Header Description */}
            <View className="mb-6">
              <Text className="text-[#2F80ED] text-[10px] font-black tracking-[1.5px] uppercase">
                Recurring Access Management
              </Text>
              <Text className="text-white text-2xl font-extrabold mt-1">
                Trusted Household Access
              </Text>
              <Text className="text-[#8F9CAE] text-xs mt-1">
                Manage credentials and keycodes for your long-term estate helpers.
              </Text>
            </View>

            {/* Registration Form Card */}
            <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-5 mb-6">
              <Text className="text-[#5A6676] text-[10px] font-bold tracking-[1px] uppercase mb-4">
                Register Trusted Individual
              </Text>

              {/* Name Input */}
              <View className="mb-4">
                <Text className="text-[#8F9CAE] text-xs font-semibold mb-2">Individual Full Name</Text>
                <TextInput
                  value={name}
                  onChangeText={setName}
                  placeholder="e.g. Florence Atieno"
                  placeholderTextColor="#5A6676"
                  className="bg-[#0A0A0C] border border-[#26262F] text-white rounded-xl px-4 py-3 text-sm focus:border-[#2F80ED]"
                />
              </View>

              {/* Role Select chips */}
              <View className="mb-4">
                <Text className="text-[#5A6676] text-[9px] font-bold mb-2 uppercase">Role / Relationship</Text>
                <View className="flex-row flex-wrap gap-2">
                  {roles.map((r) => {
                    const isSelected = role === r;
                    return (
                      <TouchableOpacity
                        key={r}
                        onPress={() => setRole(r)}
                        className={`px-3 py-2 rounded-lg border ${
                          isSelected ? 'bg-[#2F80ED]/15 border-[#2F80ED]' : 'bg-[#0A0A0C] border-[#26262F]'
                        }`}
                      >
                        <Text className={`text-[10px] font-bold ${isSelected ? 'text-white' : 'text-[#8F9CAE]'}`}>
                          {r}
                        </Text>
                      </TouchableOpacity>
                    );
                  })}
                </View>
              </View>

              {/* Schedule Select Chips */}
              <View className="mb-5">
                <Text className="text-[#5A6676] text-[9px] font-bold mb-2 uppercase">Permitted Entry Schedule</Text>
                <View className="flex-row flex-wrap gap-2">
                  {schedules.map((sch) => {
                    const isSelected = schedule === sch;
                    return (
                      <TouchableOpacity
                        key={sch}
                        onPress={() => setSchedule(sch)}
                        className={`px-3 py-2 rounded-lg border ${
                          isSelected ? 'bg-[#2F80ED]/15 border-[#2F80ED]' : 'bg-[#0A0A0C] border-[#26262F]'
                        }`}
                      >
                        <Text className={`text-[10px] font-bold ${isSelected ? 'text-white' : 'text-[#8F9CAE]'}`}>
                          {sch}
                        </Text>
                      </TouchableOpacity>
                    );
                  })}
                </View>
              </View>

              {/* Add Button */}
              <TouchableOpacity
                activeOpacity={0.8}
                onPress={handleRegister}
                className="bg-[#2F80ED] h-12 rounded-xl items-center justify-center flex-row"
              >
                <MaterialCommunityIcons name="plus" size={18} color="white" />
                <Text className="text-white font-bold text-sm ml-1">
                  Register Permanent PIN
                </Text>
              </TouchableOpacity>
            </View>

            {/* List Divider Heading */}
            <View className="flex-row items-center justify-between mb-4">
              <Text className="text-white text-sm font-extrabold">
                Registered Household Team
              </Text>
              <View className="bg-[#16161A] px-2 py-0.5 rounded-full">
                <Text className="text-[#8F9CAE] text-[10px] font-bold">{individuals.length}</Text>
              </View>
            </View>
          </View>
        }
        renderItem={({ item }) => (
          <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-4 mb-3 flex-row items-center justify-between">
            <View className="flex-row items-center flex-1 pr-3">
              <View className="bg-[#1E1E24] w-9 h-9 rounded-full items-center justify-center mr-3">
                <MaterialCommunityIcons name={getRoleIcon(item.role) as any} size={16} color="white" />
              </View>
              <View className="flex-1">
                <Text className="text-white text-sm font-bold">{item.name}</Text>
                <Text className="text-[#8F9CAE] text-xs mt-0.5">
                  {item.role} <Text className="text-[#5A6676]">• Allowed: {item.schedule}</Text>
                </Text>
              </View>
            </View>

            <View className="flex-row items-center">
              {/* Pin Code badge */}
              <View className="bg-[#0A0A0C] border border-[#2F80ED]/30 rounded-lg px-2 py-1.5 items-center mr-2">
                <Text className="text-[#5A6676] text-[7px] font-black">GATE PIN</Text>
                <Text className="text-[#2F80ED] text-xs font-bold tracking-wider font-mono">
                  {item.passCode}
                </Text>
              </View>

              <TouchableOpacity 
                onPress={() => handleRevoke(item)} 
                className="w-8 h-8 items-center justify-center"
              >
                <MaterialCommunityIcons name="account-remove-outline" size={18} color="#EB5757" />
              </TouchableOpacity>
            </View>
          </View>
        )}
        ListEmptyComponent={
          <View className="bg-[#131318]/50 border border-[#16161A] rounded-2xl p-6 items-center justify-center">
            <MaterialCommunityIcons name="shield-lock-outline" size={32} color="#26262F" />
            <Text className="text-[#8F9CAE] text-xs font-semibold mt-2">
              No long-term household workers registered.
            </Text>
          </View>
        }
      />
    </View>
  );
};
