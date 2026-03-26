package hr.algebra.recipebook.ui


import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import hr.algebra.recipebook.R
import com.google.android.material.snackbar.Snackbar
import hr.algebra.recipebook.data.remote.Category
import hr.algebra.recipebook.util.network.NetworkMonitor

class MainActivity : AppCompatActivity(), LocalRecipesFragment.OnBrowseOnlineClickListener, CategoryFragment.OnCategoryClickListener {

    private lateinit var networkMonitor: NetworkMonitor
    private var snackbar: Snackbar? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, LocalRecipesFragment())
                .commit()
        }

        networkMonitor = NetworkMonitor(this)
        networkMonitor.observe(this) { isConnected ->
            showNetworkStatus(isConnected)
        }
    }

    private fun showNetworkStatus(isConnected: Boolean) {
        val rootView = findViewById<View>(android.R.id.content)
        if (isConnected) {
            snackbar?.dismiss()
            snackbar = null
        } else {
            if (snackbar == null) {
                snackbar = Snackbar.make(rootView, "No internet connection", Snackbar.LENGTH_INDEFINITE)
                snackbar?.show()
            }
        }
    }

    override fun onBrowseOnlineClicked() {
        replaceFragment(CategoryFragment())
    }

    override fun onCategoryClicked(category: Category) {
        replaceFragment(MealListFragment.newInstance(category.name))
    }

    override fun onSupportNavigateUp(): Boolean {
        supportFragmentManager.popBackStack()
        return true
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}