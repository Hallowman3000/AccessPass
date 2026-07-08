import React from 'react';
import {
  View,
  Text,
  FlatList,
  TouchableOpacity,
} from 'react-native';
import { MaterialCommunityIcons } from '@expo/vector-icons';
import { GateAlert } from '../types/types';

interface AlertsScreenProps {
  alerts: GateAlert[];
  unreadCount: number;
  onMarkAllRead: () => Promise<void>;
  onMarkRead: (id: string) => Promise<void>;
}

export const AlertsScreen: React.FC<AlertsScreenProps> = ({
  alerts,
  unreadCount,
  onMarkAllRead,
  onMarkRead,
}) => {
  const formatTime = (timestamp: number) => {
    const date = new Date(timestamp);
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  };

  return (
    <View className="flex-1 bg-[#0A0A0C]">
      <FlatList
        data={alerts}
        keyExtractor={(item) => item.id}
        contentContainerStyle={{ padding: 20, paddingBottom: 100 }}
        showsVerticalScrollIndicator={false}
        ListHeaderComponent={
          <View className="mb-6">
            {/* Header Content */}
            <View className="flex-row justify-between items-center mb-4">
              <View className="flex-1 mr-2">
                <Text className="text-[#2F80ED] text-[10px] font-black tracking-[1.5px] uppercase">
                  Real-Time System Notifications
                </Text>
                <Text className="text-white text-2xl font-extrabold mt-1">
                  Gate Access Log
                </Text>
                <Text className="text-[#8F9CAE] text-xs mt-1">
                  Real-time feed of physical scan events logged at estate entry/exit.
                </Text>
              </View>

              {unreadCount > 0 && (
                <TouchableOpacity onPress={onMarkAllRead} className="px-3 py-1.5 bg-[#2F80ED]/10 rounded-lg">
                  <Text className="text-[#2F80ED] text-xs font-bold">Clear All</Text>
                </TouchableOpacity>
              )}
            </View>

            {/* Status overview Card */}
            <View className="bg-[#131318] border border-[#26262F] rounded-2xl p-4 mb-4 flex-row items-center">
              <View className={`w-8 h-8 rounded-full items-center justify-center mr-3 ${
                unreadCount > 0 ? 'bg-[#2F80ED]/15' : 'bg-[#26262F]'
              }`}>
                <MaterialCommunityIcons
                  name={unreadCount > 0 ? 'bell-ring' : 'bell-outline'}
                  size={16}
                  color={unreadCount > 0 ? '#2F80ED' : '#8F9CAE'}
                />
              </View>
              <View>
                <Text className="text-white text-sm font-bold">
                  {unreadCount > 0 ? `You have ${unreadCount} unread access events` : 'All gate alerts read'}
                </Text>
                <Text className="text-[#5A6676] text-xs mt-0.5">
                  Secured live websocket socket listening successfully
                </Text>
              </View>
            </View>
          </View>
        }
        renderItem={({ item }) => {
          const isEntry = item.actionType === 'ENTRY';
          const color = isEntry ? '#27AE60' : '#EB5757';
          return (
            <TouchableOpacity
              activeOpacity={0.8}
              onPress={() => onMarkRead(item.id)}
              className={`bg-[#131318] rounded-2xl p-4 mb-3 border flex-row items-center justify-between ${
                item.isRead ? 'border-[#26262F]' : 'border-[#2F80ED]/30'
              }`}
            >
              <View className="flex-row items-center flex-1 pr-3">
                {/* Unread indicator dot */}
                <View className={`w-1.5 h-1.5 rounded-full mr-2 ${item.isRead ? 'bg-transparent' : 'bg-[#2F80ED]'}`} />

                {/* Event Icon */}
                <View 
                  style={{ borderColor: `${color}30`, backgroundColor: `${color}15` }}
                  className="w-9 h-9 rounded-full border items-center justify-center mr-3"
                >
                  <MaterialCommunityIcons
                    name={isEntry ? 'login' : 'logout'}
                    size={16}
                    color={color}
                  />
                </View>

                {/* Details */}
                <View className="flex-1">
                  <Text className="text-white text-sm font-bold">{item.visitorName}</Text>
                  <Text className="text-[#8F9CAE] text-[11px] mt-0.5">
                    {isEntry ? 'Visitor checked-in at security main gate' : 'Visitor checked-out / exited community'}
                  </Text>
                </View>
              </View>

              <View className="items-end">
                <Text style={{ color }} className="text-[10px] font-black tracking-wider uppercase">
                  {item.actionType}
                </Text>
                <Text className="text-[#5A6676] text-[10px] font-mono mt-1">
                  {formatTime(item.timestamp)}
                </Text>
              </View>
            </TouchableOpacity>
          );
        }}
        ListEmptyComponent={
          <View className="py-12 items-center justify-center">
            <MaterialCommunityIcons name="bell-off-outline" size={36} color="#26262F" />
            <Text className="text-[#8F9CAE] text-xs font-semibold mt-2">No access events recorded yet.</Text>
            <Text className="text-[#5A6676] text-[10px] mt-1">Log events by simulating entries on the dashboard</Text>
          </View>
        }
      />
    </View>
  );
};
