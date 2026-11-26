package com.cq.iwa.legal

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.cq.iwa.R
import com.cq.iwa.core.ui.base.BaseActivity
import com.cq.iwa.databinding.ActivityWebPageBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WebPageActivity : BaseActivity<ActivityWebPageBinding>() {

    override fun statusBarColorRes(): Int = R.color.main_background

    override fun isLightStatusBar(): Boolean = true

    override fun observeNetworkChanges(): Boolean = false

    override fun inflateBinding(): ActivityWebPageBinding =
        ActivityWebPageBinding.inflate(layoutInflater)

    override fun initView(savedInstanceState: Bundle?) {
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val url = intent.getStringExtra(EXTRA_URL).orEmpty()
        val hidePageTitle = intent.getBooleanExtra(EXTRA_HIDE_PAGE_TITLE, false)
        binding.tvTitle.text = title
        binding.btnBack.setOnClickListener { finish() }
        val settings = binding.webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.allowFileAccess = true
        binding.webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (hidePageTitle) {
                    view?.evaluateJavascript(HIDE_PAGE_TITLE_JS, null)
                }
            }
        }
        if (url.isNotBlank()) {
            binding.webView.loadUrl(url)
        }
    }

    override fun onDestroy() {
        binding.webView.stopLoading()
        binding.webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_URL = "url"
        private const val EXTRA_HIDE_PAGE_TITLE = "hide_page_title"
        private const val HIDE_PAGE_TITLE_JS =
            "(function(){var nodes=document.querySelectorAll('h1');for(var i=0;i<nodes.length;i++){if(nodes[i].textContent.replace(/\\s/g,'')==='隐私政策'){nodes[i].style.display='none';}}})();"

        fun intent(context: Context, title: String, url: String, hidePageTitle: Boolean = false): Intent {
            return Intent(context, WebPageActivity::class.java)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_URL, url)
                .putExtra(EXTRA_HIDE_PAGE_TITLE, hidePageTitle)
        }
    }
}
