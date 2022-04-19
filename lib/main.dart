import 'package:captureapp/screens/home_page.dart';
import 'package:captureapp/screens/image_view.dart';
import 'package:flutter/material.dart';
import 'package:camera/camera.dart';

List<CameraDescription> cameras = [];
void main() async {
  WidgetsFlutterBinding.ensureInitialized();

  cameras = await availableCameras();
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      initialRoute: "/main",
      theme: ThemeData(
        colorScheme: const ColorScheme.light(primary: Colors.orange),
      ),
      onGenerateRoute: (settings) {
        if (settings.name == "/main") {
          return MaterialPageRoute(builder: (_) => const HomePage());
        }
        if (settings.name == '/image_view') {
          return MaterialPageRoute(builder: (_) => const ImageView());
        }
        // return MaterialPageRoute(builder: (_) => const HomePage());
      },
    );
  }
}
