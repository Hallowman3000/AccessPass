import React from 'react';
import {
  View,
  Text,
  FlatList,
  TouchableOpacity,
  StyleSheet,
} from 'react-native';
import { MaterialCommunityIcons } from '@expo/vector-icons';
import { VisitorPass, TrustedIndividual } from '../types/types';

interface DashboardScreenProps {
  passes: VisitorPass[];
  individuals: TrustedIndividual[];
  onViewPass: (pass: VisitorPass) => void;
  onDeletePass: (id: string, name: string) => Promise<void>;
  onTriggerSimulation: () => void;
}

export const DashboardScreen: React.FC<DashboardScreenProps> = ({
  passes,
  individuals,
  onViewPass,
  onDeletePass,
  onTriggerSimulation,
}) => {
  const activeVisitors = passes.filter((p) => p.status === 'Active on Site');
  const pendingArrivals = passes.filter((p) => p.status === 'Pending');
  const historyPasses = passes.filter((p) => p.status !== 'Pending' && p.status !== 'Active on Site');

  const getCategoryIcon = (category: string) => {
    switch (category) {
      case 'Personal Visitor': return 'account-outline';
      case 'Delivery Personnel': return 'truck-delivery-outline';
      case 'Ride-Hailing Driver': return 'car-outline';
      default: return 'account-group-outline';
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'Active on Site': return '#27AE60';
      case 'Pending': return '#F2C94C';
      case 'Checked Out': return '#8F9CAE';
      default: return '#EB5757';
    }
  };

  const renderPassRow = ({ item }: { item: VisitorPass }) => {
    const statusColor = getStatusColor(item.status);
    const dateText = new Date(item.createdAt).toLocaleDateString([], { month: 'short', day: 'numeric' });

    return (
      <TouchableOpacity
        activeOpacity={0.8}
        onPress={() => onViewPass(item)}
        className="bg-[#131318] border border-[#26262F] rounded-2xl p-4 mb-3 flex-row items-center justify-between"
      >
        <View className="flex-row items-center flex-1 pr-3">
          <View className="bg-[#1E1E24] w-9 h-9 rounded-full items-center justify-center mr-3">
            <MaterialCommunityIcons name={getCategoryIcon(item.category) as any} size={16} color="white" />
          </View>
          <View className="flex-1">
            <Text className="text-white text-sm font-bold" numberOfLines={1}>
              {item.visitorName}
            </Text>
            <View className="flex-row items-center mt-0.5">
              <Text className="text-[#8F9CAE] text-[11px]">{item.category}</Text>
              {item.vehicleRegistration && (
                <Text className="text-[#5A6676] text-[11px] font-mono">
                  {' '}• {item.vehicleRegistration}
                </Text>
              )}
            </View>
          </View>
        </View>

        <View className="flex-row items-center">
          <View className="items-end mr-1">
            {/* Status Badge */}
            <View 
              style={{ borderColor: `${statusColor}30`, backgroundColor: `${statusColor}10` }}
              className="px-2 py-0.5 border rounded-md"
            >
              <Text style={{ color: statusColor }} className="text-[8px] font-black uppercase">
                {item.status}
              </Text>
            </View>
            <Text className="text-[#5A6676] text-[10px] mt-1">{dateText}</Text>
          </View>

          <TouchableOpacity
            onPress={() => onDeletePass(item.id, item.visitorName)}
            className="w-8 h-8 items-center justify-center"
          >
            <MaterialCommunityIcons name="delete-outline" size={16} color="#EB5757" />
          </TouchableOpacity>
        </View>
      </TouchableOpacity>
    );
  };

  return (
    <View className="flex-1 bg-[#0A0A0C]">
      <FlatList
        data={[]}
        renderItem={null}
        keyExtractor={() => 'dummy'}
        contentContainerStyle={{ padding: 20, paddingBottom: 100 }}
        showsVerticalScrollIndicator={false}
        ListHeaderComponent={
          <View className="space-y-5">
            {/* Title Banner */}
            <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-5">
              <Text className="text-[#2F80ED] text-[10px] font-black tracking-[1.5px] uppercase">
                Estate Access Control
              </Text>
              <Text className="text-white text-xl font-bold mt-1">
                Nairobi West Heights
              </Text>
              <Text className="text-[#8F9CAE] text-xs mt-0.5">
                Resident access node connected securely
              </Text>
            </View>

            {/* Metrics Row */}
            <View className="flex-row gap-3">
              <View className="flex-1 bg-[#131318] border border-[#26262F] rounded-xl p-3">
                <View className="flex-row justify-between items-center mb-1">
                  <Text className="text-[#5A6676] text-[8px] font-bold uppercase">Active Site</Text>
                  <MaterialCommunityIcons name="car-connected" size={12} color="#27AE60" />
                </View>
                <Text className="text-white text-xl font-extrabold">{activeVisitors.length}</Text>
              </View>

              <View className="flex-1 bg-[#131318] border border-[#26262F] rounded-xl p-3">
                <View className="flex-row justify-between items-center mb-1">
                  <Text className="text-[#5A6676] text-[8px] font-bold uppercase">Pending</Text>
                  <MaterialCommunityIcons name="clock-outline" size={12} color="#F2C94C" />
                </View>
                <Text className="text-white text-xl font-extrabold">{pendingArrivals.length}</Text>
              </View>

              <View className="flex-1 bg-[#131318] border border-[#26262F] rounded-xl p-3">
                <View className="flex-row justify-between items-center mb-1">
                  <Text className="text-[#5A6676] text-[8px] font-bold uppercase">Long-Term</Text>
                  <MaterialCommunityIcons name="account-group" size={12} color="#9B51E0" />
                </View>
                <Text className="text-white text-xl font-extrabold">{individuals.length}</Text>
              </View>
            </View>

            {/* Simulated Activity Button */}
            <TouchableOpacity
              activeOpacity={0.8}
              onPress={onTriggerSimulation}
              className="bg-[#2F80ED]/10 border border-[#2F80ED]/45 h-11 rounded-xl items-center justify-center flex-row"
            >
              <MaterialCommunityIcons name="lightning-bolt" size={16} color="#2F80ED" />
              <Text className="text-[#2F80ED] font-bold text-xs ml-1.5">
                Simulate Real-Time Gate Scan Activity
              </Text>
            </TouchableOpacity>

            {/* Active Visitors Block */}
            <View>
              <View className="flex-row justify-between items-center mb-3">
                <Text className="text-white text-sm font-extrabold">Active Visitors on Site</Text>
                <View className="bg-[#16161A] px-2 py-0.5 rounded-full">
                  <Text className="text-[#8F9CAE] text-[10px] font-bold">{activeVisitors.length}</Text>
                </View>
              </View>
              <FlatList
                data={activeVisitors}
                keyExtractor={(item) => item.id}
                renderItem={renderPassRow}
                scrollEnabled={false}
                ListEmptyComponent={
                  <View className="bg-[#131318]/50 border border-[#16161A] rounded-2xl p-6 items-center justify-center">
                    <MaterialCommunityIcons name="inbox-outline" size={24} color="#26262F" />
                    <Text className="text-[#8F9CAE] text-xs font-semibold mt-1">No active visitors on site.</Text>
                  </View>
                }
              />
            </View>

            {/* Pending Expected Arrivals Block */}
            <View>
              <View className="flex-row justify-between items-center mb-3">
                <Text className="text-white text-sm font-extrabold">Pending Expected Arrivals</Text>
                <View className="bg-[#16161A] px-2 py-0.5 rounded-full">
                  <Text className="text-[#8F9CAE] text-[10px] font-bold">{pendingArrivals.length}</Text>
                </View>
              </View>
              <FlatList
                data={pendingArrivals}
                keyExtractor={(item) => item.id}
                renderItem={renderPassRow}
                scrollEnabled={false}
                ListEmptyComponent={
                  <View className="bg-[#131318]/50 border border-[#16161A] rounded-2xl p-6 items-center justify-center">
                    <MaterialCommunityIcons name="calendar-outline" size={24} color="#26262F" />
                    <Text className="text-[#8F9CAE] text-xs font-semibold mt-1">No pending expected arrivals.</Text>
                  </View>
                }
              />
            </View>
          </View>
        }
      />
    </View>
  );
};
