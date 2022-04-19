import 'package:flutter/services.dart';

class MyChannel {
  static const plaform = MethodChannel("auto_capture");
  static Future turnOnAutoCapture() async {
    return plaform.invokeMethod('turn_on');
  }

  static Future turnOffAutoCapture() async {
    return plaform.invokeMethod('turn_off');
  }

  static Future<bool> checkServiceIsRunning() async {
    final result = await plaform.invokeMethod("check_service_running");
    return result;
  }

  static Future<String> getImagePath() async {
    final result = await plaform.invokeMethod("get_image_path");
    return result;
  }

  static Future<void> setImageScale(int scale) async {
    return plaform.invokeMethod('set_image_scale', scale);
  }
}
