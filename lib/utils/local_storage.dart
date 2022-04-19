import 'package:captureapp/utils/app_constants.dart';
import 'package:shared_preferences/shared_preferences.dart';

class LocalStorage {
  static Future<int> getZoomScale() async {
    // Obtain shared preferences.
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(AppConstants.zoomScale) ?? 1;
  }

  static Future<bool> setZoomScale(int value) async {
    // Obtain shared preferences.
    final prefs = await SharedPreferences.getInstance();
    return prefs.setInt(AppConstants.zoomScale, value);
  }

  static Future<int> getShakeType() async {
    // Obtain shared preferences.
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(AppConstants.shakeType) ??
        AppConstants.shakeTypeVertical;
  }

  static Future<bool> setShakeType(int value) async {
    // Obtain shared preferences.
    final prefs = await SharedPreferences.getInstance();
    return prefs.setInt(AppConstants.shakeType, value);
  }
}
