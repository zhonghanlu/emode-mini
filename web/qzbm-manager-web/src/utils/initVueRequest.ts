import { useRequestProvider, setGlobalOptions } from 'vue-request'
import { VUE_REQUEST_OPTIONS_DEFAULT } from './constants'

export default () => {
  useRequestProvider(VUE_REQUEST_OPTIONS_DEFAULT)

  setGlobalOptions(VUE_REQUEST_OPTIONS_DEFAULT)
}
