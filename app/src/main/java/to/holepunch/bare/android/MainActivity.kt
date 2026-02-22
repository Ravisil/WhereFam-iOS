package to.holepunch.bare.android

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import to.holepunch.bare.kit.Worklet

class MainActivity : Activity() {
  private var worklet: Worklet? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
      requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
    }

    worklet = Worklet(null)

    try {
      worklet!!.start("/app.bundle", assets.open("app.bundle"), null)
      // TODO: Implement IPC communication to send 'start' event with documents path.
      // Example: worklet!!.incoming.write(...) if exposed, or use a custom native module.
      // The JS app expects:
      // ipc.on('start', async (data) => { const documentsPath = data['path']; ... })
    } catch (e: Exception) {
      throw RuntimeException(e)
    }
  }

  override fun onPause() {
    super.onPause()

    worklet!!.suspend()
  }

  override fun onResume() {
    super.onResume()

    worklet!!.resume()
  }

  override fun onDestroy() {
    super.onDestroy()

    worklet!!.terminate()
    worklet = null
  }
}
