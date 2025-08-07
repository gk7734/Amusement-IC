import {DefaultTheme, NavigationContainer} from "@react-navigation/native";
import {createStackNavigator} from "@react-navigation/stack";
import MainView from "../screens/MainView.tsx";


export type RootStackParamList = {
  MainView: undefined;
};

const Stack = createStackNavigator<RootStackParamList>();

const NaviTheme = {
  ...DefaultTheme,
  colors: {
    ...DefaultTheme.colors,
    background: '#090909',
    primary: '#fff',
    card: '#090909',
    text: '#fff',
    border: 'transparent',
    notification: '#fff',
  },
};

const AppNavigator = () => {
  return (
      <NavigationContainer theme={NaviTheme}>
        <Stack.Navigator
            initialRouteName="MainView"
            screenOptions={{headerShown: false}}>
          <Stack.Screen name="MainView" component={MainView} />
        </Stack.Navigator>
      </NavigationContainer>
  );
};

export default AppNavigator;
