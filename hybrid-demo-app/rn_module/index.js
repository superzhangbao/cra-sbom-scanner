import React, {useEffect, useState} from 'react';
import {SafeAreaView, ScrollView, Text, TouchableOpacity, View} from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import axios from 'axios';
import DeviceInfo from 'react-native-device-info';
import {MMKV} from 'react-native-mmkv';
import Svg, {Circle, Rect} from 'react-native-svg';

const storage = new MMKV();

function DependencyPill({name}) {
  return (
    <View style={{padding: 8, margin: 4, borderRadius: 6, backgroundColor: '#E7F1EF'}}>
      <Text>{name}</Text>
    </View>
  );
}

export default function RnSbomFeature() {
  const [scanCount, setScanCount] = useState(0);
  const [deviceName, setDeviceName] = useState('unknown');

  useEffect(() => {
    DeviceInfo.getDeviceName().then(setDeviceName);
    AsyncStorage.getItem('scanCount').then(value => setScanCount(Number(value || '0')));
  }, []);

  async function refresh() {
    try {
      await axios.get('https://example.com/rn-sbom');
    } catch (error) {
      storage.set('lastOfflineReason', String(error));
    }
    const next = scanCount + 1;
    setScanCount(next);
    await AsyncStorage.setItem('scanCount', String(next));
  }

  return (
    <SafeAreaView>
      <ScrollView contentContainerStyle={{padding: 20}}>
        <Text style={{fontSize: 24, fontWeight: '700'}}>React Native SBOM Feature</Text>
        <Text style={{marginTop: 8}}>Device: {deviceName}</Text>
        <Text style={{marginTop: 8}}>Refresh count: {scanCount}</Text>
        <Svg height="110" width="180" style={{marginTop: 18}}>
          <Rect x="0" y="0" width="180" height="110" fill="#1B6B6F" />
          <Circle cx="56" cy="54" r="28" fill="#E6C229" />
        </Svg>
        <View style={{flexDirection: 'row', flexWrap: 'wrap', marginTop: 14}}>
          {['axios', 'async-storage', 'mmkv', 'svg', 'device-info', 'lottie'].map(item => (
            <DependencyPill key={item} name={item} />
          ))}
        </View>
        <TouchableOpacity onPress={refresh} style={{marginTop: 20, padding: 14, backgroundColor: '#1B6B6F'}}>
          <Text style={{color: 'white', textAlign: 'center'}}>Refresh RN metrics</Text>
        </TouchableOpacity>
      </ScrollView>
    </SafeAreaView>
  );
}
