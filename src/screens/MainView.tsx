import {Alert, Button, StyleSheet, View} from "react-native";
import { NativeModules } from "react-native";

const { Hcef } = NativeModules;

const MainView = () => {
  const enableNfc = () => {
    Hcef.enableService('0123456789ABCDEF')
        .then(() => Alert.alert('성공', 'NFC-F 서비스가 활성화되었습니다'))
        .catch(e => Alert.alert('실패', `활성화 실패: ${e.message || e}`));
  }

  const disableNfc = () => {
    Hcef.disableService()
        .then(() => Alert.alert('성공', 'NFC-F 서비스가 비활성화되었습니다'))
        .catch(e => Alert.alert('실패', `비활성화 실패: ${e.message || e}`));
  };

  return (
      <View style={styles.container}>
        <Button title="NFC-F 서비스 활성화" onPress={enableNfc} />
        <View style={{ height: 10 }} />
        <Button title="NFC-F 서비스 비활성화" onPress={disableNfc} />
      </View>
  )
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#ffffff',
    marginTop: 50,
    paddingHorizontal: 20
  },
  text: {
    color: "#000"
  }
})

export default MainView;
