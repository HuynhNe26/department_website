import { StatusBar } from 'expo-status-bar';
import {
  Alert,
  Image,
  Pressable,
  SafeAreaView,
  ScrollView,
  StyleSheet,
  Text,
  TextInput,
  View,
} from 'react-native';
import { useEffect, useState } from 'react';

const API_URL = process.env.EXPO_PUBLIC_API_URL || 'http://localhost:8080';

const initialForm = {
  fullName: '',
  email: '',
  phone: '',
  password: '',
};

const tabs = ['overview', 'history', 'chat', 'report'];

async function request(path, options = {}) {
  const response = await fetch(`${API_URL}${path}`, {
    credentials: 'include',
    headers: {
      ...(options.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }),
      ...(options.headers || {}),
    },
    ...options,
  });

  if (!response.ok) {
    const errorBody = await response.json().catch(() => ({}));
    throw new Error(errorBody.message || 'Request failed');
  }

  return response.json().catch(() => ({}));
}

function Pill({ label, active, onPress }) {
  return (
    <Pressable style={[styles.pill, active && styles.pillActive]} onPress={onPress}>
      <Text style={[styles.pillText, active && styles.pillTextActive]}>{label}</Text>
    </Pressable>
  );
}

function Stat({ label, value, helper }) {
  return (
    <View style={styles.statCard}>
      <Text style={styles.statLabel}>{label}</Text>
      <Text style={styles.statValue}>{value}</Text>
      <Text style={styles.statHelper}>{helper}</Text>
    </View>
  );
}

function currency(value) {
  const amount = Number(value || 0);
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0,
  }).format(amount);
}

export default function App() {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState(initialForm);
  const [user, setUser] = useState(null);
  const [tab, setTab] = useState('overview');
  const [chat, setChat] = useState({ conversations: [], messages: [], draft: '' });
  const [incident, setIncident] = useState({ title: '', description: '', priority: 'MEDIUM' });

  const loadProfile = async () => {
    try {
      const data = await request('/api/users/me');
      setUser(data);
      loadChat();
    } catch (error) {
      setUser(null);
    }
  };

  const loadChat = async () => {
    try {
      const conversations = await request('/api/chat/conversations');
      const conversation = conversations[0];
      const messages = conversation ? await request(`/api/chat/conversations/${conversation.id}/messages`) : [];
      setChat((current) => ({ ...current, conversations, messages }));
    } catch (error) {
      // Ignore chat bootstrap errors on mobile preview.
    }
  };

  useEffect(() => {
    loadProfile();
  }, []);

  const submitAuth = async () => {
    try {
      if (mode === 'login') {
        await request('/api/auth/login', {
          method: 'POST',
          body: JSON.stringify({ email: form.email, password: form.password }),
        });
      } else {
        await request('/api/auth/register', {
          method: 'POST',
          body: JSON.stringify({
            fullName: form.fullName,
            email: form.email,
            password: form.password,
            phone: form.phone,
          }),
        });
      }
      await loadProfile();
    } catch (error) {
      Alert.alert('Xác thực thất bại', error.message);
    }
  };

  const sendMessage = async () => {
    const conversationId = chat.conversations[0]?.id;
    if (!conversationId || !chat.draft.trim()) {
      return;
    }

    try {
      await request(`/api/chat/conversations/${conversationId}/messages`, {
        method: 'POST',
        body: JSON.stringify({
          content: chat.draft,
          messageType: 'TEXT',
          attachmentUrl: null,
        }),
      });
      setChat((current) => ({ ...current, draft: '' }));
      loadChat();
    } catch (error) {
      Alert.alert('Không gửi được tin nhắn', error.message);
    }
  };

  const submitIncident = async () => {
    try {
      const formData = new FormData();
      formData.append('title', incident.title);
      formData.append('description', incident.description);
      formData.append('priority', incident.priority);
      await request('/api/incidents', {
        method: 'POST',
        body: formData,
      });
      setIncident({ title: '', description: '', priority: 'MEDIUM' });
      Alert.alert('Đã gửi', 'Báo cáo sự cố đã được gửi tới quản trị viên.');
    } catch (error) {
      Alert.alert('Không gửi được báo cáo', error.message);
    }
  };

  const logout = async () => {
    try {
      await request('/api/auth/logout', { method: 'POST' });
    } finally {
      setUser(null);
    }
  };

  if (!user) {
    return (
      <SafeAreaView style={styles.safe}>
        <StatusBar style="dark" />
        <ScrollView contentContainerStyle={styles.authWrapper}>
          <View style={styles.authHero}>
            <Text style={styles.kicker}>React Native companion</Text>
            <Text style={styles.title}>Ứng dụng cư dân quản lý phòng trọ trên điện thoại.</Text>
            <Text style={styles.subtitle}>
              Dùng cùng backend Spring Boot. Hãy đặt `EXPO_PUBLIC_API_URL` trỏ tới server thật khi chạy trên thiết bị.
            </Text>
          </View>

          <View style={styles.card}>
            <Text style={styles.sectionTitle}>{mode === 'login' ? 'Đăng nhập' : 'Đăng ký cư dân'}</Text>

            {mode === 'register' ? (
              <TextInput
                placeholder="Họ tên"
                placeholderTextColor="#7a8f8b"
                style={styles.input}
                value={form.fullName}
                onChangeText={(value) => setForm((current) => ({ ...current, fullName: value }))}
              />
            ) : null}

            <TextInput
              placeholder="Email"
              placeholderTextColor="#7a8f8b"
              style={styles.input}
              keyboardType="email-address"
              autoCapitalize="none"
              value={form.email}
              onChangeText={(value) => setForm((current) => ({ ...current, email: value }))}
            />

            {mode === 'register' ? (
              <TextInput
                placeholder="Số điện thoại"
                placeholderTextColor="#7a8f8b"
                style={styles.input}
                value={form.phone}
                onChangeText={(value) => setForm((current) => ({ ...current, phone: value }))}
              />
            ) : null}

            <TextInput
              placeholder="Mật khẩu"
              placeholderTextColor="#7a8f8b"
              style={styles.input}
              secureTextEntry
              value={form.password}
              onChangeText={(value) => setForm((current) => ({ ...current, password: value }))}
            />

            <Pressable style={styles.primaryButton} onPress={submitAuth}>
              <Text style={styles.primaryButtonText}>{mode === 'login' ? 'Đăng nhập' : 'Tạo tài khoản'}</Text>
            </Pressable>

            <Pressable style={styles.linkButton} onPress={() => setMode((current) => current === 'login' ? 'register' : 'login')}>
              <Text style={styles.linkButtonText}>{mode === 'login' ? 'Chưa có tài khoản? Đăng ký' : 'Đã có tài khoản? Đăng nhập'}</Text>
            </Pressable>
          </View>
        </ScrollView>
      </SafeAreaView>
    );
  }

  const currentUtility = user.currentMonthUtility || {};

  return (
    <SafeAreaView style={styles.safe}>
      <StatusBar style="dark" />
      <ScrollView contentContainerStyle={styles.appWrapper}>
        <View style={styles.headerCard}>
          <View>
            <Text style={styles.kicker}>Tháng hiện tại</Text>
            <Text style={styles.titleSmall}>{new Date(currentUtility.billingMonth || Date.now()).toLocaleDateString('vi-VN', { month: 'long', year: 'numeric' })}</Text>
            <Text style={styles.subtitle}>Xin chào {user.fullName}. Màn hình đầu tiên luôn là thông tin người dùng và tháng hiện tại.</Text>
          </View>
          <Pressable style={styles.secondaryButton} onPress={logout}>
            <Text style={styles.secondaryButtonText}>Đăng xuất</Text>
          </Pressable>
        </View>

        <View style={styles.tabRow}>
          {tabs.map((item) => (
            <Pill key={item} label={item.toUpperCase()} active={tab === item} onPress={() => setTab(item)} />
          ))}
        </View>

        {tab === 'overview' ? (
          <>
            <View style={styles.statGrid}>
              <Stat label="Điện tháng này" value={`${currentUtility.electricityUsage || 0} kWh`} helper="Từ ảnh công tơ" />
              <Stat label="Nước tháng này" value={`${currentUtility.waterUsage || 0} m³`} helper="Từ ảnh công tơ" />
              <Stat label="Chi phí tháng này" value={currency(currentUtility.totalCost)} helper="Điện + nước" />
              <Stat label="Tiền thuê" value={currency(user.contract?.monthlyRent)} helper="Theo hợp đồng" />
            </View>

            <View style={styles.card}>
              <Text style={styles.sectionTitle}>Thông tin người dùng</Text>
              <Text style={styles.rowText}>Email: {user.email}</Text>
              <Text style={styles.rowText}>Điện thoại: {user.phone || 'Chưa cập nhật'}</Text>
              <Text style={styles.rowText}>Phòng: {user.contract?.roomCode || '--'}</Text>
              <Text style={styles.rowText}>Hết hạn hợp đồng: {user.contract?.endDate || '--'}</Text>
            </View>

            <View style={styles.card}>
              <Text style={styles.sectionTitle}>Ảnh minh chứng</Text>
              <View style={styles.imageRow}>
                <Image source={{ uri: currentUtility.electricityImageUrl || 'https://placehold.co/400x300?text=Electricity' }} style={styles.evidenceImage} />
                <Image source={{ uri: currentUtility.waterImageUrl || 'https://placehold.co/400x300?text=Water' }} style={styles.evidenceImage} />
              </View>
            </View>
          </>
        ) : null}

        {tab === 'history' ? (
          <View style={styles.card}>
            <Text style={styles.sectionTitle}>Lịch sử sử dụng và thanh toán</Text>
            {(user.recentUtilities || []).map((item) => (
              <View key={item.id} style={styles.listItem}>
                <Text style={styles.listTitle}>{item.billingMonth}</Text>
                <Text style={styles.rowText}>Điện: {item.electricityUsage} kWh | Nước: {item.waterUsage} m³</Text>
                <Text style={styles.rowText}>Tổng tiền: {currency(item.totalCost)}</Text>
              </View>
            ))}
          </View>
        ) : null}

        {tab === 'chat' ? (
          <View style={styles.card}>
            <Text style={styles.sectionTitle}>Chat với admin</Text>
            {(chat.messages || []).map((message) => (
              <View key={message.id} style={[styles.chatBubble, message.senderType === 'ADMIN' ? styles.chatBubbleAdmin : undefined]}>
                <Text style={styles.chatSender}>{message.senderType}</Text>
                <Text style={styles.rowText}>{message.content}</Text>
              </View>
            ))}
            <TextInput
              style={[styles.input, styles.chatInput]}
              placeholder="Nhắn cho admin hoặc AI..."
              placeholderTextColor="#7a8f8b"
              value={chat.draft}
              onChangeText={(value) => setChat((current) => ({ ...current, draft: value }))}
            />
            <Pressable style={styles.primaryButton} onPress={sendMessage}>
              <Text style={styles.primaryButtonText}>Gửi tin nhắn</Text>
            </Pressable>
          </View>
        ) : null}

        {tab === 'report' ? (
          <View style={styles.card}>
            <Text style={styles.sectionTitle}>Báo cáo sự cố</Text>
            <TextInput
              style={styles.input}
              placeholder="Tiêu đề"
              placeholderTextColor="#7a8f8b"
              value={incident.title}
              onChangeText={(value) => setIncident((current) => ({ ...current, title: value }))}
            />
            <TextInput
              style={[styles.input, styles.multiline]}
              placeholder="Mô tả sự cố"
              placeholderTextColor="#7a8f8b"
              value={incident.description}
              multiline
              numberOfLines={4}
              onChangeText={(value) => setIncident((current) => ({ ...current, description: value }))}
            />
            <Pressable style={styles.primaryButton} onPress={submitIncident}>
              <Text style={styles.primaryButtonText}>Gửi báo cáo</Text>
            </Pressable>
          </View>
        ) : null}
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: {
    flex: 1,
    backgroundColor: '#f5efe4',
  },
  authWrapper: {
    padding: 20,
    gap: 20,
  },
  appWrapper: {
    padding: 18,
    gap: 16,
  },
  authHero: {
    padding: 22,
    borderRadius: 28,
    backgroundColor: '#fff8ef',
    borderWidth: 1,
    borderColor: '#ecdcc5',
    gap: 10,
  },
  headerCard: {
    padding: 20,
    borderRadius: 28,
    backgroundColor: '#d96b32',
    gap: 18,
  },
  kicker: {
    textTransform: 'uppercase',
    letterSpacing: 2,
    color: '#f7e5d0',
    fontSize: 11,
    fontWeight: '700',
  },
  title: {
    fontSize: 30,
    lineHeight: 38,
    fontWeight: '800',
    color: '#10211f',
  },
  titleSmall: {
    fontSize: 24,
    lineHeight: 30,
    fontWeight: '800',
    color: '#fffdf8',
  },
  subtitle: {
    fontSize: 15,
    lineHeight: 22,
    color: '#fff7ed',
  },
  card: {
    padding: 18,
    borderRadius: 24,
    backgroundColor: '#ffffff',
    borderWidth: 1,
    borderColor: '#e8eceb',
    gap: 12,
  },
  sectionTitle: {
    fontSize: 18,
    fontWeight: '800',
    color: '#10211f',
  },
  input: {
    borderRadius: 16,
    backgroundColor: '#f8faf9',
    borderWidth: 1,
    borderColor: '#d8e1df',
    paddingHorizontal: 14,
    paddingVertical: 14,
    color: '#163937',
  },
  multiline: {
    minHeight: 120,
    textAlignVertical: 'top',
  },
  primaryButton: {
    borderRadius: 18,
    backgroundColor: '#0f766e',
    paddingVertical: 15,
    alignItems: 'center',
  },
  primaryButtonText: {
    color: '#ffffff',
    fontWeight: '700',
  },
  secondaryButton: {
    alignSelf: 'flex-start',
    borderRadius: 16,
    backgroundColor: '#fff7ed',
    paddingHorizontal: 16,
    paddingVertical: 12,
  },
  secondaryButtonText: {
    color: '#b74f18',
    fontWeight: '700',
  },
  linkButton: {
    alignItems: 'center',
  },
  linkButtonText: {
    color: '#0f766e',
    fontWeight: '700',
  },
  tabRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
  },
  pill: {
    borderRadius: 999,
    backgroundColor: '#fff',
    paddingHorizontal: 14,
    paddingVertical: 10,
    borderWidth: 1,
    borderColor: '#dbe5e3',
  },
  pillActive: {
    backgroundColor: '#0f766e',
    borderColor: '#0f766e',
  },
  pillText: {
    color: '#274643',
    fontWeight: '700',
    fontSize: 12,
  },
  pillTextActive: {
    color: '#ffffff',
  },
  statGrid: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 12,
  },
  statCard: {
    width: '47%',
    minWidth: 150,
    padding: 16,
    borderRadius: 22,
    backgroundColor: '#fff',
    borderWidth: 1,
    borderColor: '#e1e8e6',
    gap: 6,
  },
  statLabel: {
    color: '#4c6662',
    fontSize: 12,
  },
  statValue: {
    color: '#10211f',
    fontSize: 20,
    fontWeight: '800',
  },
  statHelper: {
    color: '#6a817d',
    fontSize: 12,
  },
  rowText: {
    color: '#24403d',
    fontSize: 14,
    lineHeight: 20,
  },
  imageRow: {
    flexDirection: 'row',
    gap: 10,
  },
  evidenceImage: {
    width: '48%',
    height: 140,
    borderRadius: 18,
  },
  listItem: {
    borderBottomWidth: 1,
    borderBottomColor: '#eef2f1',
    paddingBottom: 12,
    marginBottom: 12,
  },
  listTitle: {
    color: '#10211f',
    fontWeight: '700',
    marginBottom: 4,
  },
  chatBubble: {
    borderRadius: 18,
    padding: 12,
    backgroundColor: '#f6faf9',
  },
  chatBubbleAdmin: {
    backgroundColor: '#e5f3f1',
  },
  chatSender: {
    color: '#0f766e',
    fontSize: 12,
    fontWeight: '700',
    marginBottom: 4,
  },
  chatInput: {
    minHeight: 72,
    textAlignVertical: 'top',
  },
});
